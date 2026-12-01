package br.com.urnacidade.testes;

import br.com.urnacidade.dados.FirebaseService;
import br.com.urnacidade.dados.FirestoreRepositorio;
import br.com.urnacidade.modelo.Candidato;

/**
 * Confere a conexão com o Firestore antes da apresentação.
 * Só faz leitura: lista os candidatos e conta votos e sessões. Não grava nada.
 */
public class TesteConexaoFirebase {

    public static void main(String[] args) throws Exception {
        FirestoreRepositorio repo = new FirestoreRepositorio();
        repo.iniciar();
        System.out.println("Conectado! Credencial: " + FirebaseService.getCaminhoCredencial());
        System.out.println("Fonte: " + repo.getDescricaoFonte() + " · latência " + repo.getLatenciaMs() + " ms");
        System.out.println("Candidatos encontrados: " + repo.getCandidatos().size());
        for (Candidato c : repo.getCandidatos()) {
            System.out.println("  " + c.getCargo().getNome() + " " + c.getNumero() + " - " + c.getNome() + " (" + c.getPartido() + ")");
        }
        Thread.sleep(3000); // espera os listeners trazerem votos e sessões
        System.out.println("Votos: " + repo.getQuantidadeVotos() + " · Sessões: " + repo.getSessoes());
        System.exit(0);
    }
}
