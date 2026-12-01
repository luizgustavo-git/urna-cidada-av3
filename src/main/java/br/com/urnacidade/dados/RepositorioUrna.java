package br.com.urnacidade.dados;

import br.com.urnacidade.modelo.Apuracao;
import br.com.urnacidade.modelo.Candidato;
import br.com.urnacidade.modelo.Cargo;
import br.com.urnacidade.modelo.Votacao;
import br.com.urnacidade.modelo.Voto;

import javax.swing.SwingUtilities;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Abstração da fonte de dados da urna. A interface gráfica só conhece esta
 * classe; quem decide se os dados vêm do Firestore ou da memória é a subclasse.
 * Mantém uma cópia local dos candidatos e votos e avisa a tela quando algo muda.
 */
public abstract class RepositorioUrna {

    public enum Estado { CONECTANDO, CONECTADO, DEMONSTRACAO, ERRO }

    private final List<Runnable> ouvintes = new CopyOnWriteArrayList<>();
    private volatile List<Candidato> candidatos = Collections.emptyList();
    private volatile List<Voto> votos = Collections.emptyList();
    private volatile int sessoes;
    private volatile Estado estado = Estado.CONECTANDO;
    private volatile String mensagemErro = "";
    private volatile long latenciaMs = -1;

    /** Abre a conexão e começa a sincronizar os dados. */
    public abstract void iniciar() throws Exception;

    /** Grava os votos e o registro da sessão de um eleitor. */
    public abstract void salvarVotacao(Votacao votacao) throws Exception;

    /** Cria ou altera um candidato. "anterior" é null quando é um cadastro novo. */
    public abstract void salvarCandidato(Candidato novo, Candidato anterior) throws Exception;

    public abstract void excluirCandidato(Candidato candidato) throws Exception;

    /** Apaga todos os votos e sessões (usado para recomeçar uma demonstração). */
    public abstract void zerarApuracao() throws Exception;

    /** Texto curto que descreve a origem dos dados. */
    public abstract String getDescricaoFonte();

    // ---------- consultas (rápidas, feitas na cópia local) ----------

    public List<Candidato> getCandidatos() { return candidatos; }

    public List<Candidato> getCandidatos(Cargo cargo) {
        List<Candidato> lista = new ArrayList<>();
        for (Candidato c : candidatos) if (c.getCargo() == cargo) lista.add(c);
        return lista;
    }

    public Candidato buscarCandidato(String numero, Cargo cargo) {
        for (Candidato c : candidatos) {
            if (c.getCargo() == cargo && c.getNumero().equals(numero)) return c;
        }
        return null;
    }

    public Apuracao getApuracao() { return new Apuracao(candidatos, votos, sessoes); }

    public int getQuantidadeVotos() { return votos.size(); }
    public int getSessoes() { return sessoes; }
    public Estado getEstado() { return estado; }
    public String getMensagemErro() { return mensagemErro; }
    public long getLatenciaMs() { return latenciaMs; }

    /** Impede dois candidatos com o mesmo número no mesmo cargo. */
    protected void validarNumeroUnico(Candidato novo, Candidato anterior) {
        Candidato existente = buscarCandidato(novo.getNumero(), novo.getCargo());
        if (existente != null && existente != anterior) {
            throw new IllegalArgumentException("Já existe um candidato com o número "
                    + novo.getNumero() + " para " + novo.getCargo().getNome() + ".");
        }
    }

    // ---------- atualização do estado local ----------

    protected void definirCandidatos(List<Candidato> lista) {
        List<Candidato> copia = new ArrayList<>(lista);
        Collections.sort(copia);
        candidatos = Collections.unmodifiableList(copia);
        notificar();
    }

    protected void definirVotos(List<Voto> lista) {
        votos = Collections.unmodifiableList(new ArrayList<>(lista));
        notificar();
    }

    protected void definirSessoes(int quantidade) {
        sessoes = quantidade;
        notificar();
    }

    protected void definirEstado(Estado novo, String erro) {
        estado = novo;
        mensagemErro = erro == null ? "" : erro;
        notificar();
    }

    protected void definirLatencia(long ms) {
        latenciaMs = ms;
        notificar();
    }

    // ---------- observadores (padrão Observer) ----------

    public void adicionarOuvinte(Runnable ouvinte) { ouvintes.add(ouvinte); }

    protected void notificar() {
        for (Runnable r : ouvintes) SwingUtilities.invokeLater(r);
    }
}
