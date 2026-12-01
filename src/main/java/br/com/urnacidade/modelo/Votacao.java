package br.com.urnacidade.modelo;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Sessão de votação de um eleitor: um voto por cargo, na ordem do enum Cargo.
 * Regras de negócio ficam aqui, separadas da interface gráfica.
 */
public class Votacao {

    private final String id;
    private StatusVotacao status;
    private LocalDateTime dataHoraInicio;
    private LocalDateTime dataHoraFim;
    private final List<Voto> votos = new ArrayList<>();

    public Votacao() {
        this.id = UUID.randomUUID().toString();
        this.status = StatusVotacao.NAO_INICIADA;
    }

    public void iniciarVotacao() {
        if (status != StatusVotacao.NAO_INICIADA) {
            throw new IllegalStateException("Votação já iniciada.");
        }
        dataHoraInicio = LocalDateTime.now();
        status = StatusVotacao.EM_ANDAMENTO;
    }

    /** Cargo que está sendo votado agora (ou null se todos já foram votados). */
    public Cargo getCargoAtual() {
        Cargo[] cargos = Cargo.values();
        return votos.size() < cargos.length ? cargos[votos.size()] : null;
    }

    public void registrarVoto(Voto voto) {
        if (status != StatusVotacao.EM_ANDAMENTO) {
            throw new IllegalStateException("Votação não está em andamento.");
        }
        if (voto == null) {
            throw new IllegalArgumentException("Voto inválido.");
        }
        Cargo esperado = getCargoAtual();
        if (esperado == null) {
            throw new IllegalStateException("Todos os cargos já foram votados.");
        }
        if (voto.getCargo() != esperado) {
            throw new IllegalArgumentException("Cargo incorreto. Esperado: " + esperado.getNome());
        }
        votos.add(voto);
    }

    public boolean isCompleta() {
        return getCargoAtual() == null;
    }

    public void finalizarVotacao() {
        if (status != StatusVotacao.EM_ANDAMENTO) {
            throw new IllegalStateException("Votação não está em andamento.");
        }
        if (!isCompleta()) {
            throw new IllegalStateException("É necessário votar em todos os cargos antes de finalizar.");
        }
        dataHoraFim = LocalDateTime.now();
        status = StatusVotacao.FINALIZADA;
    }

    /** Documento no formato da coleção "votacoes". */
    public Map<String, Object> paraDocumento() {
        Map<String, Object> dados = new LinkedHashMap<>();
        dados.put("status", status.name());
        dados.put("dataHoraInicio", String.valueOf(dataHoraInicio));
        dados.put("dataHoraFim", String.valueOf(dataHoraFim));
        dados.put("quantidadeVotos", votos.size());
        return dados;
    }

    public String getId() { return id; }
    public StatusVotacao getStatus() { return status; }
    public LocalDateTime getDataHoraInicio() { return dataHoraInicio; }
    public LocalDateTime getDataHoraFim() { return dataHoraFim; }
    public List<Voto> getVotos() { return Collections.unmodifiableList(votos); }
}
