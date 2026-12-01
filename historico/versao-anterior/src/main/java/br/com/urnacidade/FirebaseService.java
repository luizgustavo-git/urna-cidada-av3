package br.com.urnacidade;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.cloud.FirestoreClient;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.QuerySnapshot;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutionException;

import java.io.FileInputStream;
import java.io.IOException;

public class FirebaseService {
     private static Firestore db;

    public static void conectar() throws IOException {

        if (db != null) {
            return;
        }

        String caminho = System.getenv("GOOGLE_APPLICATION_CREDENTIALS");

        if (caminho == null || caminho.isBlank()) {
            throw new IOException(
                "Configure a variavel GOOGLE_APPLICATION_CREDENTIALS."
            );
        }

        try (FileInputStream arquivo = new FileInputStream(caminho)) {

            if (FirebaseApp.getApps().isEmpty()) {
                FirebaseOptions options = FirebaseOptions.builder()
                    .setCredentials(GoogleCredentials.fromStream(arquivo))
                    .build();

                FirebaseApp.initializeApp(options);
            }
        }

        db = FirestoreClient.getFirestore();

        System.out.println("Firebase conectado com sucesso!");
    }

    public static Firestore getDb() {
        if (db == null) {
            throw new IllegalStateException(
                "Firebase ainda nao foi conectado."
            );
        }

        return db;
    }

    public static void salvarVoto(Voto voto)
        throws InterruptedException, ExecutionException {

    Map<String, Object> dados = new HashMap<>();

    dados.put("cargo", voto.getCargo());
    dados.put("numeroCandidato", voto.getNumeroCandidato());
    dados.put("tipo", voto.getTipo().name());
    dados.put("dataHora", voto.getDataHora().toString());

    getDb()
        .collection("votos")
        .document(voto.getId())
        .set(dados)
        .get();

    System.out.println("Voto salvo no Firebase com sucesso!");
    }

    public static Candidato buscarCandidato(String numero, String cargo)
        throws InterruptedException, ExecutionException {

    QuerySnapshot resultado = getDb()
            .collection("candidatos")
            .whereEqualTo("numero", numero)
            .whereEqualTo("cargo", cargo)
            .get()
            .get();
            System.out.println("Número pesquisado: [" + numero + "]");
            System.out.println("Cargo pesquisado: [" + cargo + "]");
            System.out.println("Candidatos encontrados: " + resultado.size());

    if (resultado.isEmpty()) {
        return null;
    }

    DocumentSnapshot documento = resultado.getDocuments().get(0);

    System.out.println("Nome encontrado: " + documento.getString("nome"));
    System.out.println("Partido encontrado: " + documento.getString("partido"));
    System.out.println("Cargo encontrado: " + documento.getString("cargo"));

    String nome = documento.getString("nome");
    String partido = documento.getString("partido");
    String foto = documento.getString("foto");

    if (cargo.equals("DEPUTADO_FEDERAL")) {
        String estado = documento.getString("estado");

        return new DeputadoFederal(
                nome, numero, partido, foto, estado
        );
    } else if (cargo.equals("PRESIDENTE")) {
        String planoGoverno = documento.getString("planoGoverno");

        return new Presidente(
                nome, numero, partido, foto, planoGoverno
        );
    }

    return null;
    }

    
    public static void salvarVotacao(Votacao votacao)
            throws InterruptedException, ExecutionException {

        Map<String, Object> dados = new HashMap<>();

        dados.put("status", votacao.getStatus());
        dados.put("dataHoraInicio",
                votacao.getDataHoraInicio().toString());
        dados.put("dataHoraFim",
                votacao.getDataHoraFim().toString());

        getDb()
            .collection("votacoes")
            .document(votacao.getId())
            .set(dados)
            .get();

        System.out.println("Sessão de votação salva no Firebase!");
    }

}
