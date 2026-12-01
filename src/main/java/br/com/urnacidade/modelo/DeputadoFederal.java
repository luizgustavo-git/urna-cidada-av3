package br.com.urnacidade.modelo;

import java.util.Map;

/** Cargo proporcional: número de 4 dígitos e estado (UF) que representa. */
public class DeputadoFederal extends Candidato {

    private final String estado;

    public DeputadoFederal(String nome, String numero, String partido,
                           String foto, String descricao, String estado) {
        super(nome, numero, partido, foto, descricao);
        this.estado = estado == null ? "" : estado.trim().toUpperCase();
    }

    public String getEstado() { return estado; }

    @Override
    public Cargo getCargo() { return Cargo.DEPUTADO_FEDERAL; }

    @Override
    public String getDetalhe() {
        return estado.isEmpty() ? "" : "Estado: " + estado;
    }

    @Override
    protected void preencherDocumento(Map<String, Object> dados) {
        dados.put("estado", estado);
    }

    @Override
    public String exibirDados() {
        return super.exibirDados() + "\nEstado: " + estado;
    }
}
