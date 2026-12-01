package br.com.urnacidade.modelo;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Totaliza os votos por cargo. Percentuais são calculados sobre os votos
 * válidos, como na Justiça Eleitoral (brancos e nulos não entram na conta).
 */
public class Apuracao {

    /** Linha da apuração: um candidato e quantos votos recebeu. */
    public static class Linha {
        private final Candidato candidato;
        private final String numero;
        private final long votos;
        private final double percentual;

        Linha(Candidato candidato, String numero, long votos, double percentual) {
            this.candidato = candidato;
            this.numero = numero;
            this.votos = votos;
            this.percentual = percentual;
        }

        public Candidato getCandidato() { return candidato; }
        public String getNumero() { return numero; }
        public long getVotos() { return votos; }
        /** Percentual dos votos válidos, de 0 a 100. */
        public double getPercentual() { return percentual; }
        public String getNome() { return candidato != null ? candidato.getNome() : "Candidato removido"; }
        public String getPartido() { return candidato != null ? candidato.getPartido() : "—"; }
    }

    /** Resultado de um cargo. */
    public static class Resultado {
        private final Cargo cargo;
        private final List<Linha> linhas;
        private final long validos, brancos, nulos;

        Resultado(Cargo cargo, List<Linha> linhas, long validos, long brancos, long nulos) {
            this.cargo = cargo;
            this.linhas = linhas;
            this.validos = validos;
            this.brancos = brancos;
            this.nulos = nulos;
        }

        public Cargo getCargo() { return cargo; }
        public List<Linha> getLinhas() { return linhas; }
        public long getValidos() { return validos; }
        public long getBrancos() { return brancos; }
        public long getNulos() { return nulos; }
        public long getTotal() { return validos + brancos + nulos; }

        /** Candidato mais votado, ou null se ainda não houver voto válido. */
        public Linha getLider() {
            if (linhas.isEmpty() || linhas.get(0).getVotos() == 0) return null;
            return linhas.get(0);
        }
    }

    private final Map<Cargo, Resultado> resultados = new EnumMap<>(Cargo.class);
    private final int sessoes;

    public Apuracao(Collection<Candidato> candidatos, Collection<Voto> votos, int sessoes) {
        this.sessoes = sessoes;
        for (Cargo cargo : Cargo.values()) {
            resultados.put(cargo, calcular(cargo, candidatos, votos));
        }
    }

    private static Resultado calcular(Cargo cargo, Collection<Candidato> candidatos, Collection<Voto> votos) {
        long brancos = 0, nulos = 0, validos = 0;
        Map<String, Long> porNumero = new HashMap<>();
        for (Voto v : votos) {
            if (v.getCargo() != cargo) continue;
            switch (v.getTipo()) {
                case BRANCO: brancos++; break;
                case NULO: nulos++; break;
                default:
                    validos++;
                    porNumero.merge(v.getNumeroCandidato(), 1L, Long::sum);
            }
        }
        List<Linha> linhas = new ArrayList<>();
        for (Candidato c : candidatos) {
            if (c.getCargo() != cargo) continue;
            long n = porNumero.getOrDefault(c.getNumero(), 0L);
            porNumero.remove(c.getNumero());
            linhas.add(new Linha(c, c.getNumero(), n, percentual(n, validos)));
        }
        // votos em números que não existem mais no cadastro
        for (Map.Entry<String, Long> e : porNumero.entrySet()) {
            linhas.add(new Linha(null, e.getKey(), e.getValue(), percentual(e.getValue(), validos)));
        }
        linhas.sort((a, b) -> b.getVotos() != a.getVotos()
                ? Long.compare(b.getVotos(), a.getVotos())
                : a.getNumero().compareTo(b.getNumero()));
        return new Resultado(cargo, Collections.unmodifiableList(linhas), validos, brancos, nulos);
    }

    private static double percentual(long parte, long total) {
        return total == 0 ? 0 : 100.0 * parte / total;
    }

    public Resultado getResultado(Cargo cargo) { return resultados.get(cargo); }

    public int getSessoes() { return sessoes; }

    public long getTotalVotos() { return somar(TipoVoto.VALIDO) + somar(TipoVoto.BRANCO) + somar(TipoVoto.NULO); }

    public long somar(TipoVoto tipo) {
        long t = 0;
        for (Resultado r : resultados.values()) {
            t += tipo == TipoVoto.VALIDO ? r.getValidos() : tipo == TipoVoto.BRANCO ? r.getBrancos() : r.getNulos();
        }
        return t;
    }
}
