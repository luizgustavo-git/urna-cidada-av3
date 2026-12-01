package br.com.urnacidade;

public abstract class Candidato {
    private String nome;
    private String numero;
    private String partido;
    private String foto;

    public Candidato(String nome, String numero, String partido, String foto) {
        this.nome = nome;
        this.numero = numero;
        this.partido = partido;
        this.foto = foto;
    }

    public String getNome() {
        return nome;
    }

    public String getNumero() {
        return numero;
    }

    public String getPartido() {
        return partido;
    }

    public String getFoto() {
        return foto;
    }

    public abstract String getCargo();

    public String exibirDados() {
        return "Nome: " + nome +
               "\nNumero: " + numero +
               "\nPartido: " + partido +
               "\nCargo: " + getCargo();
    }
}
