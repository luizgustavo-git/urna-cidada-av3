package br.com.urnacidade.modelo;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/** Um voto para um cargo. Não guarda nenhum dado do eleitor (voto secreto). */
public class Voto {

    private final String id;
    private final Cargo cargo;
    private final String numeroCandidato;
    private final TipoVoto tipo;
    private final LocalDateTime dataHora;
    private final String votacaoId;

    /** Usado para reconstruir um voto lido do banco. */
    public Voto(String id, Cargo cargo, String numeroCandidato, TipoVoto tipo,
                LocalDateTime dataHora, String votacaoId) {
        this.id = id;
        this.cargo = cargo;
        this.numeroCandidato = numeroCandidato == null ? "" : numeroCandidato;
        this.tipo = tipo;
        this.dataHora = dataHora;
        this.votacaoId = votacaoId;
    }

    private Voto(Cargo cargo, String numero, TipoVoto tipo, String votacaoId) {
        this(UUID.randomUUID().toString(), cargo, numero, tipo, LocalDateTime.now(), votacaoId);
    }

    public static Voto valido(Cargo cargo, String numero, String votacaoId) {
        return new Voto(cargo, numero, TipoVoto.VALIDO, votacaoId);
    }

    public static Voto nulo(Cargo cargo, String numeroDigitado, String votacaoId) {
        return new Voto(cargo, numeroDigitado, TipoVoto.NULO, votacaoId);
    }

    public static Voto branco(Cargo cargo, String votacaoId) {
        return new Voto(cargo, "", TipoVoto.BRANCO, votacaoId);
    }

    /** Documento no formato da coleção "votos". */
    public Map<String, Object> paraDocumento() {
        Map<String, Object> dados = new LinkedHashMap<>();
        dados.put("cargo", cargo.name());
        dados.put("numeroCandidato", numeroCandidato);
        dados.put("tipo", tipo.name());
        dados.put("dataHora", dataHora.toString());
        if (votacaoId != null) dados.put("votacaoId", votacaoId);
        return dados;
    }

    public String getId() { return id; }
    public Cargo getCargo() { return cargo; }
    public String getNumeroCandidato() { return numeroCandidato; }
    public TipoVoto getTipo() { return tipo; }
    public LocalDateTime getDataHora() { return dataHora; }
    public String getVotacaoId() { return votacaoId; }
}
