package br.com.urnacidade.dados;

import br.com.urnacidade.modelo.Candidato;
import br.com.urnacidade.modelo.Cargo;
import br.com.urnacidade.modelo.Votacao;
import br.com.urnacidade.modelo.Voto;

import java.util.ArrayList;
import java.util.List;

/**
 * Modo demonstração: guarda tudo na memória do computador.
 * Serve de plano B quando não há internet ou credencial no dia da oficina.
 * Os dados somem ao fechar o programa.
 */
public class MemoriaRepositorio extends RepositorioUrna {

    private final List<Candidato> candidatos = new ArrayList<>();
    private final List<Voto> votos = new ArrayList<>();
    private int sessoes;

    @Override
    public void iniciar() {
        // Candidatos fictícios, sem relação com partidos ou políticos reais.
        candidatos.add(Candidato.criar(Cargo.DEPUTADO_FEDERAL, "João Silva", "1234", "ABC", "", "Candidato fictício", "BA"));
        candidatos.add(Candidato.criar(Cargo.DEPUTADO_FEDERAL, "Juliana Santos", "2345", "DEF", "", "Candidata fictícia", "BA"));
        candidatos.add(Candidato.criar(Cargo.DEPUTADO_FEDERAL, "Pedro Almeida", "3456", "GHI", "", "Candidato fictício", "BA"));
        candidatos.add(Candidato.criar(Cargo.PRESIDENTE, "Ana Martins", "15", "JKL", "", "Candidata fictícia", "Educação em tempo integral"));
        candidatos.add(Candidato.criar(Cargo.PRESIDENTE, "Carlos Oliveira", "27", "MNO", "", "Candidato fictício", "Saúde mais perto de casa"));
        candidatos.add(Candidato.criar(Cargo.PRESIDENTE, "Mariane Souza", "40", "PQR", "", "Candidata fictícia", "Transporte público acessível"));
        definirCandidatos(candidatos);
        definirLatencia(0);
        definirEstado(Estado.DEMONSTRACAO, null);
    }

    @Override
    public synchronized void salvarVotacao(Votacao votacao) {
        votos.addAll(votacao.getVotos());
        sessoes++;
        definirVotos(votos);
        definirSessoes(sessoes);
    }

    @Override
    public synchronized void salvarCandidato(Candidato novo, Candidato anterior) {
        validarNumeroUnico(novo, anterior);
        if (anterior != null) candidatos.remove(anterior);
        candidatos.add(novo);
        definirCandidatos(candidatos);
    }

    @Override
    public synchronized void excluirCandidato(Candidato candidato) {
        candidatos.remove(candidato);
        definirCandidatos(candidatos);
    }

    @Override
    public synchronized void zerarApuracao() {
        votos.clear();
        sessoes = 0;
        definirVotos(votos);
        definirSessoes(0);
    }

    @Override
    public String getDescricaoFonte() {
        return "Modo demonstração · dados apenas na memória";
    }
}
