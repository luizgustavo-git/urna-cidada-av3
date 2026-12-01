package br.com.urnacidade;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Votacao {

    private String id;
    private LocalDateTime dataHoraInicio;
    private LocalDateTime dataHoraFim;
    private String status;
    private List<Voto> votos;

    public Votacao() {
        this.id = UUID.randomUUID().toString();
        this.status = "NAO_INICIADA";
        this.votos = new ArrayList<>();
    }

    public void iniciarVotacao() {
        if (!status.equals("NAO_INICIADA")) {
            throw new IllegalStateException("Votacao ja iniciada.");
        }

        dataHoraInicio = LocalDateTime.now();
        status = "EM_ANDAMENTO";
    }

    public void registrarVoto(Voto voto) {
        if (!status.equals("EM_ANDAMENTO")) {
            throw new IllegalStateException("Votacao nao esta em andamento.");
        }

        if (voto == null) {
            throw new IllegalArgumentException("Voto invalido.");
        }

        String cargoEsperado;

        if (votos.size() == 0) {
            cargoEsperado = "DEPUTADO_FEDERAL";
        } else if (votos.size() == 1) {
            cargoEsperado = "PRESIDENTE";
        } else {
            throw new IllegalStateException("Os dois votos ja foram registrados.");
        }

        if (!cargoEsperado.equals(voto.getCargo())) {
            throw new IllegalArgumentException(
                "Cargo incorreto. Esperado: " + cargoEsperado
            );
        }

        votos.add(voto);
    }

    public void finalizarVotacao() {
        if (!status.equals("EM_ANDAMENTO")) {
            throw new IllegalStateException("Votacao nao esta em andamento.");
        }

        if (votos.size() != 2) {
            throw new IllegalStateException(
                "E necessario votar nos dois cargos antes de finalizar."
            );
        }

        dataHoraFim = LocalDateTime.now();
        status = "FINALIZADA";
    }

    public String getId() {
        return id;
    }

    public String getStatus() {
        return status;
    }

    public LocalDateTime getDataHoraInicio() {
        return dataHoraInicio;
    }

    public LocalDateTime getDataHoraFim() {
        return dataHoraFim;
    }

    public List<Voto> getVotos(String cargo) {
        List<Voto> resultado = new ArrayList<>();

        for (Voto voto : votos) {
            if (voto.getCargo().equals(cargo)) {
                resultado.add(voto);
            }
        }

        return resultado;
    }
}
