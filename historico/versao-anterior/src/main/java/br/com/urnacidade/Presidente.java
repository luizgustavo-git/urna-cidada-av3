package br.com.urnacidade;

public class Presidente extends Candidato{
     private String planoGoverno;

    public Presidente(String nome, String numero, String partido,
                      String foto, String planoGoverno) {
        super(nome, numero, partido, foto);
        this.planoGoverno = planoGoverno;
    }

    public String getPlanoGoverno() {
        return planoGoverno;
    }

    public void setPlanoGoverno(String planoGoverno) {
        this.planoGoverno = planoGoverno;
    }

    @Override
    public String getCargo() {
        return "Presidente";
    }

    @Override
    public String exibirDados() {
        return super.exibirDados() +
               "\nPlano de Governo: " + planoGoverno;
    }
}
