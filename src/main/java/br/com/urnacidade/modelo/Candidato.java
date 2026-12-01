package br.com.urnacidade.modelo;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Abstração de um candidato. Cada cargo é uma subclasse (herança) que
 * define o próprio cargo e suas informações específicas (polimorfismo).
 */
public abstract class Candidato implements Comparable<Candidato> {

    private final String nome;
    private final String numero;
    private final String partido;
    private final String foto;
    private final String descricao;
    private String idDocumento;

    protected Candidato(String nome, String numero, String partido, String foto, String descricao) {
        this.nome = obrigatorio(nome, "nome");
        this.numero = obrigatorio(numero, "número");
        this.partido = obrigatorio(partido, "partido");
        this.foto = foto == null ? "" : foto.trim();
        this.descricao = descricao == null ? "" : descricao.trim();
        validarNumero();
    }

    private static String obrigatorio(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException("Informe o " + campo + " do candidato.");
        }
        return valor.trim();
    }

    private void validarNumero() {
        int esperado = getCargo().getDigitos();
        if (!numero.matches("\\d{" + esperado + "}")) {
            throw new IllegalArgumentException(
                "O número para " + getCargo().getNome() + " deve ter " + esperado + " dígitos.");
        }
    }

    /** Cargo disputado: cada subclasse responde de forma diferente. */
    public abstract Cargo getCargo();

    /** Informação específica do cargo (estado, plano de governo...). */
    public abstract String getDetalhe();

    /** Campos extras que a subclasse grava no banco. */
    protected abstract void preencherDocumento(Map<String, Object> dados);

    /** Monta o documento no formato da coleção "candidatos" do Firestore. */
    public final Map<String, Object> paraDocumento() {
        Map<String, Object> dados = new LinkedHashMap<>();
        dados.put("cargo", getCargo().name());
        dados.put("numero", numero);
        dados.put("nome", nome);
        dados.put("partido", partido);
        dados.put("foto", foto);
        dados.put("descricao", descricao);
        preencherDocumento(dados);
        return dados;
    }

    /** Id do documento: usa o original do banco ou o padrão cargo_numero. */
    public String getIdDocumento() {
        return idDocumento != null ? idDocumento : getCargo().getPrefixoDocumento() + "_" + numero;
    }

    public void setIdDocumento(String idDocumento) { this.idDocumento = idDocumento; }

    public String getNome() { return nome; }
    public String getNumero() { return numero; }
    public String getPartido() { return partido; }
    public String getFoto() { return foto; }
    public String getDescricao() { return descricao; }

    public String getIniciais() {
        String[] partes = nome.split("\\s+");
        String ini = partes[0].substring(0, 1);
        if (partes.length > 1) ini += partes[partes.length - 1].substring(0, 1);
        return ini.toUpperCase();
    }

    public String exibirDados() {
        return "Nome: " + nome
             + "\nNúmero: " + numero
             + "\nPartido: " + partido
             + "\nCargo: " + getCargo().getNome();
    }

    @Override
    public int compareTo(Candidato outro) {
        int c = getCargo().compareTo(outro.getCargo());
        return c != 0 ? c : numero.compareTo(outro.numero);
    }

    /** Fábrica: cria a subclasse correta a partir do cargo. */
    public static Candidato criar(Cargo cargo, String nome, String numero, String partido,
                                  String foto, String descricao, String extra) {
        switch (cargo) {
            case DEPUTADO_FEDERAL:
                return new DeputadoFederal(nome, numero, partido, foto, descricao, extra);
            case PRESIDENTE:
                return new Presidente(nome, numero, partido, foto, descricao, extra);
            default:
                throw new IllegalArgumentException("Cargo não suportado: " + cargo);
        }
    }
}
