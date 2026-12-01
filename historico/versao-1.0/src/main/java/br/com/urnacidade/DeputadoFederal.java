package br.com.urnacidade;

public class DeputadoFederal extends Candidato {
    private String estado;

    public DeputadoFederal(String nome, String numero, String partido,
                           String foto, String estado) {
        super(nome, numero, partido, foto);
        this.estado = estado;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    @Override
    public String getCargo() {
        return "Deputado Federal";
    }

    @Override
    public String exibirDados() {
        return super.exibirDados() +
               "\nEstado: " + estado;
    }
}
