package br.com.urnacidade.dados;

import br.com.urnacidade.modelo.Candidato;
import br.com.urnacidade.modelo.Cargo;
import br.com.urnacidade.modelo.TipoVoto;
import br.com.urnacidade.modelo.Votacao;
import br.com.urnacidade.modelo.Voto;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import com.google.cloud.firestore.QuerySnapshot;
import com.google.cloud.firestore.WriteBatch;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Repositório ligado ao Firebase Cloud Firestore.
 * Usa "snapshot listeners": o Firestore avisa sozinho quando um voto ou
 * candidato muda, então a apuração é em tempo real sem consultar o banco
 * repetidamente (economiza leituras do plano gratuito).
 *
 * Coleções (as mesmas da versão anterior, nada é migrado):
 *   candidatos -> cargo, numero, nome, partido, foto, descricao, estado | planoGoverno
 *   votos      -> cargo, numeroCandidato, tipo, dataHora, votacaoId
 *   votacoes   -> status, dataHoraInicio, dataHoraFim, quantidadeVotos
 */
public class FirestoreRepositorio extends RepositorioUrna {

    private static final String CANDIDATOS = "candidatos";
    private static final String VOTOS = "votos";
    private static final String VOTACOES = "votacoes";

    private Firestore db;

    @Override
    public void iniciar() throws Exception {
        db = FirebaseService.conectar();

        // Primeira leitura síncrona: confirma que a credencial funciona e mede a latência.
        long inicio = System.nanoTime();
        QuerySnapshot primeiros = db.collection(CANDIDATOS).get().get();
        definirLatencia((System.nanoTime() - inicio) / 1_000_000);
        definirCandidatos(lerCandidatos(primeiros));
        definirEstado(Estado.CONECTADO, null);

        db.collection(CANDIDATOS).addSnapshotListener((snap, erro) -> {
            if (erro != null) { falha(erro); return; }
            if (snap != null) definirCandidatos(lerCandidatos(snap));
        });
        db.collection(VOTOS).addSnapshotListener((snap, erro) -> {
            if (erro != null) { falha(erro); return; }
            if (snap != null) definirVotos(lerVotos(snap));
        });
        db.collection(VOTACOES).addSnapshotListener((snap, erro) -> {
            if (erro != null) { falha(erro); return; }
            if (snap != null) definirSessoes(snap.size());
        });
    }

    private void falha(Exception erro) {
        definirEstado(Estado.ERRO, erro.getMessage());
    }

    private static List<Candidato> lerCandidatos(QuerySnapshot snap) {
        List<Candidato> lista = new ArrayList<>();
        for (QueryDocumentSnapshot d : snap.getDocuments()) {
            try {
                Cargo cargo = Cargo.deId(d.getString("cargo"));
                if (cargo == null) continue;
                String extra = cargo == Cargo.DEPUTADO_FEDERAL ? d.getString("estado") : d.getString("planoGoverno");
                Candidato c = Candidato.criar(cargo, d.getString("nome"), texto(d, "numero"),
                        d.getString("partido"), d.getString("foto"), d.getString("descricao"), extra);
                c.setIdDocumento(d.getId());
                lista.add(c);
            } catch (RuntimeException ignorado) {
                // documento incompleto: é ignorado para não travar a urna
                System.err.println("Candidato ignorado (" + d.getId() + "): " + ignorado.getMessage());
            }
        }
        return lista;
    }

    private static List<Voto> lerVotos(QuerySnapshot snap) {
        List<Voto> lista = new ArrayList<>();
        for (QueryDocumentSnapshot d : snap.getDocuments()) {
            Cargo cargo = Cargo.deId(d.getString("cargo"));
            TipoVoto tipo;
            try {
                tipo = TipoVoto.valueOf(String.valueOf(d.getString("tipo")));
            } catch (IllegalArgumentException e) {
                continue;
            }
            if (cargo == null) continue;
            lista.add(new Voto(d.getId(), cargo, texto(d, "numeroCandidato"), tipo,
                    data(d.getString("dataHora")), d.getString("votacaoId")));
        }
        return lista;
    }

    /** Lê um campo como texto, mesmo que tenha sido gravado como número no console. */
    private static String texto(DocumentSnapshot d, String campo) {
        Object v = d.get(campo);
        if (v == null) return "";
        if (v instanceof Number) return String.valueOf(((Number) v).longValue());
        return v.toString().trim();
    }

    private static LocalDateTime data(String texto) {
        try {
            return texto == null ? null : LocalDateTime.parse(texto);
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    public void salvarVotacao(Votacao votacao) throws Exception {
        WriteBatch lote = db.batch();
        for (Voto voto : votacao.getVotos()) {
            lote.set(db.collection(VOTOS).document(voto.getId()), voto.paraDocumento());
        }
        lote.set(db.collection(VOTACOES).document(votacao.getId()), votacao.paraDocumento());

        long inicio = System.nanoTime();
        lote.commit().get();   // tudo ou nada: votos e sessão gravados juntos
        definirLatencia((System.nanoTime() - inicio) / 1_000_000);
    }

    @Override
    public void salvarCandidato(Candidato novo, Candidato anterior) throws Exception {
        validarNumeroUnico(novo, anterior);
        WriteBatch lote = db.batch();
        if (anterior != null && !anterior.getIdDocumento().equals(novo.getIdDocumento())) {
            lote.delete(db.collection(CANDIDATOS).document(anterior.getIdDocumento()));
        }
        lote.set(db.collection(CANDIDATOS).document(novo.getIdDocumento()), novo.paraDocumento());
        lote.commit().get();
    }

    @Override
    public void excluirCandidato(Candidato candidato) throws Exception {
        db.collection(CANDIDATOS).document(candidato.getIdDocumento()).delete().get();
    }

    @Override
    public void zerarApuracao() throws Exception {
        apagarColecao(VOTOS);
        apagarColecao(VOTACOES);
    }

    private void apagarColecao(String nome) throws Exception {
        List<QueryDocumentSnapshot> docs = db.collection(nome).get().get().getDocuments();
        for (int i = 0; i < docs.size(); i += 400) {          // limite do Firestore: 500 por lote
            WriteBatch lote = db.batch();
            for (QueryDocumentSnapshot d : docs.subList(i, Math.min(i + 400, docs.size()))) {
                lote.delete(d.getReference());
            }
            lote.commit().get();
        }
    }

    @Override
    public String getDescricaoFonte() {
        String projeto = FirebaseService.getIdProjeto();
        return "Firebase Cloud Firestore" + (projeto.isEmpty() ? "" : " · " + projeto);
    }
}
