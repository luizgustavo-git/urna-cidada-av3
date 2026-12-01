package br.com.urnacidade.modelo;

/**
 * Cargos disputados na simulação, na ordem em que aparecem na urna.
 * O nome do enum (ex.: DEPUTADO_FEDERAL) é o valor gravado no Firestore.
 */
public enum Cargo {

    DEPUTADO_FEDERAL("Deputado Federal", 4, "Proporcional", "deputado"),
    PRESIDENTE("Presidente", 2, "Majoritário", "presidente");

    private final String nome;
    private final int digitos;
    private final String sistema;
    private final String prefixoDocumento;

    Cargo(String nome, int digitos, String sistema, String prefixoDocumento) {
        this.nome = nome;
        this.digitos = digitos;
        this.sistema = sistema;
        this.prefixoDocumento = prefixoDocumento;
    }

    public String getNome() { return nome; }
    public int getDigitos() { return digitos; }
    public String getSistema() { return sistema; }
    public String getPrefixoDocumento() { return prefixoDocumento; }

    /** Posição do cargo na sequência de votação (1, 2...). */
    public int getOrdem() { return ordinal() + 1; }

    /** Converte o texto salvo no banco em um Cargo; devolve null se for desconhecido. */
    public static Cargo deId(String id) {
        if (id == null) return null;
        for (Cargo c : values()) {
            if (c.name().equalsIgnoreCase(id.trim())) return c;
        }
        return null;
    }
}
