package br.com.urnacidade.ui;

import br.com.urnacidade.dados.RepositorioUrna;
import br.com.urnacidade.modelo.Apuracao;
import br.com.urnacidade.modelo.Cargo;
import br.com.urnacidade.ui.componentes.BarraVotos;
import br.com.urnacidade.ui.componentes.Cartao;
import br.com.urnacidade.ui.componentes.ColunaLayout;
import br.com.urnacidade.ui.componentes.Etiqueta;
import br.com.urnacidade.ui.componentes.Icone;
import br.com.urnacidade.ui.componentes.Medidas;
import br.com.urnacidade.ui.componentes.Pagina;
import br.com.urnacidade.ui.componentes.Tema;
import br.com.urnacidade.ui.componentes.Ui;
import br.com.urnacidade.ui.urna.UrnaEletronica;

import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.LayoutManager;
import java.util.HashMap;
import java.util.Map;

/** Página inicial: apresentação, a urna e os painéis de banco de dados e apuração. */
public class PainelUrna extends Pagina {

    private final RepositorioUrna repositorio;
    private final Etiqueta statusBanco = new Etiqueta("CONECTANDO", Tema.ALERTA, Tema.ALERTA_CLARO);
    private final JLabel registros = metrica(), eleitores = metrica(), latencia = metrica();
    private final br.com.urnacidade.ui.componentes.Paragrafo fonte = new br.com.urnacidade.ui.componentes.Paragrafo(" ", Tema.mono(Font.PLAIN, 11.5f), Tema.SUAVE, 300);
    private final JPanel listaApuracao = Ui.coluna(14);
    private final Map<String, BarraVotos> barras = new HashMap<>();

    public PainelUrna(RepositorioUrna repositorio) {
        super(1280);
        this.repositorio = repositorio;
        JPanel c = getConteudo();
        c.add(criarApresentacao());

        JPanel lateral = Ui.coluna(18);
        lateral.add(criarCartaoBanco());
        lateral.add(criarCartaoApuracao());

        JPanel linha = Ui.transparente(new LinhaUrna(370, 22, 1080));
        linha.add(new UrnaEletronica(repositorio));
        linha.add(lateral);
        c.add(linha);

        repositorio.adicionarOuvinte(this::atualizar);
        atualizar();
    }

    private JComponent criarApresentacao() {
        JPanel textos = Ui.coluna(10);
        textos.add(Ui.sobrelinha("Projeto de Extensão · Ciência da Computação · UNIJORGE"));
        JLabel titulo = Ui.rotulo("<html>Urna Cidadã — <span style='color:#1E3A8A'>Eleições 2026</span></html>",
                Tema.titulo(46), Tema.TINTA);
        textos.add(titulo);
        textos.add(Ui.paragrafo("Simulador educativo de votação: o mesário libera a urna, o eleitor digita o número do "
                + "candidato, confere a foto e confirma. Cada voto é gravado no banco de dados em nuvem e a apuração "
                + "atualiza na hora. Candidatos fictícios — não é um sistema oficial da Justiça Eleitoral.", 16, Tema.SUAVE));

        JPanel chips = Ui.linha(8,
                chip("Teclado numérico", Icone.Tipo.URNA),
                chip("Branco e nulo", Icone.Tipo.CHECK),
                chip("Apuração ao vivo", Icone.Tipo.PULSO));
        JPanel p = Ui.transparente(new BorderLayout(24, 0));
        p.add(textos, BorderLayout.CENTER);
        JPanel chipsBase = Ui.transparente(new BorderLayout());
        chipsBase.add(chips, BorderLayout.SOUTH);
        p.add(chipsBase, BorderLayout.EAST);
        return p;
    }

    private static Etiqueta chip(String texto, Icone.Tipo icone) {
        Etiqueta e = new Etiqueta(texto, Tema.TEXTO, Color.WHITE).borda(Tema.BORDA_FORTE).icone(icone);
        e.setFont(Tema.fonte(Font.PLAIN, 12.5f));
        return e;
    }

    private static JLabel metrica() {
        return Ui.rotulo("—", Tema.titulo(26), Tema.TINTA);
    }

    private static JComponent tituloCartao(Icone.Tipo icone, String texto, JComponent direita) {
        JLabel t = Ui.rotulo(texto.toUpperCase(), Tema.sobrelinha(12f), Tema.TINTA);
        t.setIcon(new Icone(icone, 18, Tema.PRIMARIA));
        t.setIconTextGap(10);
        return Ui.extremos(t, direita);
    }

    private JComponent criarCartaoBanco() {
        Cartao cartao = new Cartao(new ColunaLayout(16));
        cartao.add(tituloCartao(Icone.Tipo.BANCO, "Banco de dados", statusBanco));
        JPanel numeros = Ui.transparente(new GridLayout(1, 3, 10, 0));
        numeros.add(bloco("Votos", registros));
        numeros.add(bloco("Eleitores", eleitores));
        numeros.add(bloco("Latência", latencia));
        cartao.add(numeros);

        JPanel caixaFonte = new Cartao(new ColunaLayout(0)).fundo(new Color(0xF6F8FB)).borda(null).raio(10).semSombra().margem(8, 12, 10);
        caixaFonte.add(fonte);
        cartao.add(caixaFonte);
        return cartao;
    }

    private static JComponent bloco(String rotulo, JLabel valor) {
        JPanel p = Ui.transparente(new BorderLayout(0, 2));
        p.add(Ui.rotulo(rotulo.toUpperCase(), Tema.sobrelinha(10), Tema.SUAVE), BorderLayout.NORTH);
        p.add(valor, BorderLayout.CENTER);
        return p;
    }

    private JComponent criarCartaoApuracao() {
        Cartao cartao = new Cartao(new ColunaLayout(16));
        cartao.add(tituloCartao(Icone.Tipo.PULSO, "Apuração",
                new Etiqueta("AO VIVO", Tema.SUCESSO, Tema.SUCESSO_CLARO).ponto(Tema.SUCESSO)));
        cartao.add(listaApuracao);
        return cartao;
    }

    /** Chamado sempre que o repositório avisa que algo mudou. */
    private void atualizar() {
        switch (repositorio.getEstado()) {
            case CONECTADO: statusBanco.definir("CONECTADO", Tema.SUCESSO, Tema.SUCESSO_CLARO, Tema.SUCESSO); break;
            case DEMONSTRACAO: statusBanco.definir("DEMONSTRAÇÃO", Tema.ALERTA, Tema.ALERTA_CLARO, Tema.ALERTA); break;
            case ERRO: statusBanco.definir("ERRO", Tema.PERIGO, Tema.PERIGO_CLARO, Tema.PERIGO); break;
            default: statusBanco.definir("CONECTANDO", Tema.ALERTA, Tema.ALERTA_CLARO, Tema.ALERTA);
        }
        registros.setText(String.valueOf(repositorio.getQuantidadeVotos()));
        eleitores.setText(String.valueOf(repositorio.getSessoes()));
        long ms = repositorio.getLatenciaMs();
        latencia.setText(ms < 0 ? "—" : "<html>" + ms + "<span style='font-size:11px;color:#64748B'> ms</span></html>");
        fonte.setText(repositorio.getEstado() == RepositorioUrna.Estado.ERRO
                ? "Erro: " + repositorio.getMensagemErro() : repositorio.getDescricaoFonte());

        Apuracao apuracao = repositorio.getApuracao();
        listaApuracao.removeAll();
        for (Cargo cargo : Cargo.values()) {
            Apuracao.Resultado r = apuracao.getResultado(cargo);
            JPanel bloco = Ui.coluna(10);
            bloco.add(Ui.extremos(Ui.sobrelinha(cargo.getNome(), Tema.DESTAQUE),
                    Ui.rotulo(r.getTotal() + (r.getTotal() == 1 ? " voto" : " votos"), Tema.fonte(Font.PLAIN, 12), Tema.SUAVE)));
            for (Apuracao.Linha l : r.getLinhas()) bloco.add(linhaCandidato(cargo, l));
            bloco.add(Ui.rotulo("Brancos " + r.getBrancos() + "  ·  Nulos " + r.getNulos(), Tema.fonte(Font.PLAIN, 12), Tema.SUAVE));
            listaApuracao.add(bloco);
        }
        listaApuracao.revalidate();
        listaApuracao.repaint();
        revalidate();
    }

    private JComponent linhaCandidato(Cargo cargo, Apuracao.Linha l) {
        JLabel nome = Ui.rotulo("<html><b>" + escapar(l.getNome()) + "</b>&nbsp;&nbsp;<span style='color:#64748B;font-size:10px'>"
                + l.getNumero() + "</span></html>", Tema.fonte(Font.PLAIN, 14), Tema.TINTA);
        JLabel votos = Ui.rotulo("<html><b>" + l.getVotos() + "</b>&nbsp;<span style='color:#64748B;font-size:10px'>"
                + Math.round(l.getPercentual()) + "%</span></html>", Tema.fonte(Font.PLAIN, 14), Tema.TINTA);
        BarraVotos barra = barras.computeIfAbsent(cargo.name() + l.getNumero(), k -> new BarraVotos(Tema.PRIMARIA, 7));
        barra.setValor(l.getPercentual() / 100.0);
        JPanel p = Ui.coluna(5);
        p.add(Ui.extremos(nome, votos));
        p.add(barra);
        p.add(Ui.rotulo(l.getPartido(), Tema.fonte(Font.PLAIN, 11.5f), Tema.SUAVE));
        return p;
    }

    static String escapar(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    /**
     * Coloca a urna e a coluna lateral lado a lado; em telas estreitas,
     * a coluna lateral desce para baixo da urna.
     */
    private static class LinhaUrna implements LayoutManager {
        private final int larguraLateral, espaco, limite;

        LinhaUrna(int larguraLateral, int espaco, int limite) {
            this.larguraLateral = larguraLateral;
            this.espaco = espaco;
            this.limite = limite;
        }

        private boolean ladoALado(Container p) { return p.getWidth() == 0 || p.getWidth() >= limite; }

        @Override
        public Dimension preferredLayoutSize(Container p) {
            Component urna = p.getComponent(0), lateral = p.getComponent(1);
            int w = p.getWidth() > 0 ? p.getWidth() : limite;
            if (ladoALado(p)) {
                int h = Math.max(urna.getPreferredSize().height, Medidas.alturaPara(lateral, larguraLateral));
                return new Dimension(w, h);
            }
            return new Dimension(w, urna.getPreferredSize().height + espaco + Medidas.alturaPara(lateral, w));
        }

        @Override
        public void layoutContainer(Container p) {
            Component urna = p.getComponent(0), lateral = p.getComponent(1);
            int w = p.getWidth();
            int hu = urna.getPreferredSize().height;
            if (ladoALado(p)) {
                urna.setBounds(0, 0, w - larguraLateral - espaco, hu);
                lateral.setBounds(w - larguraLateral, 0, larguraLateral, Medidas.alturaPara(lateral, larguraLateral));
            } else {
                urna.setBounds(0, 0, w, hu);
                lateral.setBounds(0, hu + espaco, w, Medidas.alturaPara(lateral, w));
            }
        }

        @Override public Dimension minimumLayoutSize(Container p) { return new Dimension(0, 0); }
        @Override public void addLayoutComponent(String n, Component c) { }
        @Override public void removeLayoutComponent(Component c) { }
    }
}
