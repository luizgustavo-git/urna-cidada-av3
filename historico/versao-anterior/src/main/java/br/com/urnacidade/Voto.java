package br.com.urnacidade;

import java.time.LocalDateTime;
import java.util.UUID;

public class Voto {
    private String id;
    private String cargo;
    private String numeroCandidato;
    private TipoVoto tipo;
    private LocalDateTime dataHora;

    public Voto(String cargo, String numeroCandidato, TipoVoto tipo) {
        this.id = UUID.randomUUID().toString();
        this.cargo = cargo;
        this.numeroCandidato = numeroCandidato;
        this.tipo = tipo;
        this.dataHora = LocalDateTime.now();
    }

    public String getId() {
        return id;
    }

    public String getCargo() {
        return cargo;
    }

    public String getNumeroCandidato() {
        return numeroCandidato;
    }

    public TipoVoto getTipo() {
        return tipo;
    }

    public LocalDateTime getDataHora() {
        return dataHora;
    }
}
