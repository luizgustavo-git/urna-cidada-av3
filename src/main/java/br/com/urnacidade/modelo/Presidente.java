package br.com.urnacidade.modelo;

import java.util.Map;

/** Cargo majoritário: número de 2 dígitos e plano de governo. */
public class Presidente extends Candidato {

    private final String planoGoverno;

    public Presidente(String nome, String numero, String partido,
                      String foto, String descricao, String planoGoverno) {
        super(nome, numero, partido, foto, descricao);
        this.planoGoverno = planoGoverno == null ? "" : planoGoverno.trim();
    }

    public String getPlanoGoverno() { return planoGoverno; }

    @Override
    public Cargo getCargo() { return Cargo.PRESIDENTE; }

    @Override
    public String getDetalhe() {
        return planoGoverno.isEmpty() ? "" : "Plano: " + planoGoverno;
    }

    @Override
    protected void preencherDocumento(Map<String, Object> dados) {
        dados.put("planoGoverno", planoGoverno);
    }

    @Override
    public String exibirDados() {
        return super.exibirDados() + "\nPlano de Governo: " + planoGoverno;
    }
}
