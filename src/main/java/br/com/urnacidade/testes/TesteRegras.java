package br.com.urnacidade.testes;

import br.com.urnacidade.dados.MemoriaRepositorio;
import br.com.urnacidade.modelo.Apuracao;
import br.com.urnacidade.modelo.Candidato;
import br.com.urnacidade.modelo.Cargo;
import br.com.urnacidade.modelo.DeputadoFederal;
import br.com.urnacidade.modelo.Presidente;
import br.com.urnacidade.modelo.StatusVotacao;
import br.com.urnacidade.modelo.Votacao;
import br.com.urnacidade.modelo.Voto;

/**
 * Testes das regras de negócio, sem precisar do Firebase.
 * Executar: botão "Run" nesta classe no VS Code.
 */
public class TesteRegras {

    private static int ok, falhas;

    public static void main(String[] args) throws Exception {
        // Herança e polimorfismo
        Candidato dep = Candidato.criar(Cargo.DEPUTADO_FEDERAL, "João Silva", "1234", "ABC", "", "", "BA");
        Candidato pres = Candidato.criar(Cargo.PRESIDENTE, "Ana Martins", "15", "JKL", "", "", "Educação");
        verificar("fábrica cria DeputadoFederal", dep instanceof DeputadoFederal);
        verificar("fábrica cria Presidente", pres instanceof Presidente);
        verificar("polimorfismo: getDetalhe do deputado", dep.getDetalhe().equals("Estado: BA"));
        verificar("polimorfismo: getDetalhe do presidente", pres.getDetalhe().equals("Plano: Educação"));
        verificar("id do documento segue o padrão do banco", dep.getIdDocumento().equals("deputado_1234"));
        verificar("documento tem o campo estado", "BA".equals(dep.paraDocumento().get("estado")));

        // Validação de dados (encapsulamento)
        verificar("número com dígitos errados é recusado",
                lancaErro(() -> Candidato.criar(Cargo.PRESIDENTE, "X", "123", "P", "", "", "")));
        verificar("nome vazio é recusado",
                lancaErro(() -> Candidato.criar(Cargo.PRESIDENTE, " ", "12", "P", "", "", "")));

        // Sessão de votação: ordem dos cargos e finalização
        Votacao v = new Votacao();
        verificar("não registra voto antes de iniciar", lancaErro(() -> v.registrarVoto(Voto.branco(Cargo.DEPUTADO_FEDERAL, v.getId()))));
        v.iniciarVotacao();
        verificar("primeiro cargo é Deputado Federal", v.getCargoAtual() == Cargo.DEPUTADO_FEDERAL);
        verificar("recusa voto fora de ordem", lancaErro(() -> v.registrarVoto(Voto.branco(Cargo.PRESIDENTE, v.getId()))));
        verificar("não finaliza incompleta", lancaErro(v::finalizarVotacao));
        v.registrarVoto(Voto.valido(Cargo.DEPUTADO_FEDERAL, "1234", v.getId()));
        verificar("segundo cargo é Presidente", v.getCargoAtual() == Cargo.PRESIDENTE);
        v.registrarVoto(Voto.nulo(Cargo.PRESIDENTE, "99", v.getId()));
        v.finalizarVotacao();
        verificar("sessão finalizada", v.getStatus() == StatusVotacao.FINALIZADA);
        verificar("voto não guarda dados do eleitor", !v.getVotos().get(0).paraDocumento().containsKey("eleitor"));

        // Apuração com o repositório em memória
        MemoriaRepositorio repo = new MemoriaRepositorio();
        repo.iniciar();
        verificar("busca candidato pelo número", repo.buscarCandidato("1234", Cargo.DEPUTADO_FEDERAL) != null);
        verificar("número inexistente devolve null", repo.buscarCandidato("9999", Cargo.DEPUTADO_FEDERAL) == null);
        repo.salvarVotacao(v);
        Votacao v2 = new Votacao();
        v2.iniciarVotacao();
        v2.registrarVoto(Voto.valido(Cargo.DEPUTADO_FEDERAL, "2345", v2.getId()));
        v2.registrarVoto(Voto.valido(Cargo.PRESIDENTE, "15", v2.getId()));
        v2.finalizarVotacao();
        repo.salvarVotacao(v2);
        Votacao v3 = new Votacao();
        v3.iniciarVotacao();
        v3.registrarVoto(Voto.valido(Cargo.DEPUTADO_FEDERAL, "1234", v3.getId()));
        v3.registrarVoto(Voto.branco(Cargo.PRESIDENTE, v3.getId()));
        v3.finalizarVotacao();
        repo.salvarVotacao(v3);

        Apuracao a = repo.getApuracao();
        Apuracao.Resultado dr = a.getResultado(Cargo.DEPUTADO_FEDERAL);
        Apuracao.Resultado pr = a.getResultado(Cargo.PRESIDENTE);
        verificar("3 eleitores", a.getSessoes() == 3);
        verificar("6 votos no total", a.getTotalVotos() == 6);
        verificar("líder de deputado é João Silva", dr.getLider().getNome().equals("João Silva"));
        verificar("João Silva tem 2/3 dos válidos", Math.abs(dr.getLider().getPercentual() - 66.67) < 0.1);
        verificar("presidente: 1 válido, 1 branco, 1 nulo",
                pr.getValidos() == 1 && pr.getBrancos() == 1 && pr.getNulos() == 1);
        verificar("percentual usa só válidos (Ana Martins = 100%)", pr.getLider().getPercentual() == 100.0);
        verificar("recusa número repetido no cadastro", lancaErro(() ->
                repo.salvarCandidato(Candidato.criar(Cargo.PRESIDENTE, "Outra", "15", "XYZ", "", "", ""), null)));
        repo.zerarApuracao();
        verificar("zerar apaga votos", repo.getApuracao().getTotalVotos() == 0 && repo.getSessoes() == 0);

        System.out.println();
        System.out.println(ok + " testes passaram, " + falhas + " falharam.");
        if (falhas > 0) System.exit(1);
    }

    private interface Acao { void executar() throws Exception; }

    private static boolean lancaErro(Acao acao) {
        try { acao.executar(); return false; } catch (Exception e) { return true; }
    }

    private static void verificar(String descricao, boolean condicao) {
        System.out.println((condicao ? "  OK    " : "  FALHA ") + descricao);
        if (condicao) ok++; else falhas++;
    }
}
