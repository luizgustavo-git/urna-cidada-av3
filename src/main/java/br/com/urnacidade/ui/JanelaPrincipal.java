package br.com.urnacidade.ui;

import br.com.urnacidade.dados.RepositorioUrna;
import br.com.urnacidade.ui.componentes.Botao;
import br.com.urnacidade.ui.componentes.Etiqueta;
import br.com.urnacidade.ui.componentes.Icone;
import br.com.urnacidade.ui.componentes.Tema;
import br.com.urnacidade.ui.componentes.Ui;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Janela do aplicativo: menu no topo e as quatro páginas. */
public class JanelaPrincipal extends JFrame {

    private final RepositorioUrna repositorio;
    private final CardLayout paginas = new CardLayout();
    private final JPanel conteudo = new JPanel(paginas);
    private final Map<String, Botao> abas = new LinkedHashMap<>();
    private final Etiqueta status = new Etiqueta("CONECTANDO", Tema.ALERTA, Tema.ALERTA_CLARO);

    public JanelaPrincipal(RepositorioUrna repositorio) {
        super("Urna Cidadã — Simulador Educativo de Votação · UNIJORGE");
        this.repositorio = repositorio;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setIconImages(List.of(iconeJanela(16), iconeJanela(32), iconeJanela(64)));
        setMinimumSize(new Dimension(1000, 680));
        setSize(1440, 900);
        setLocationRelativeTo(null);
        setExtendedState(MAXIMIZED_BOTH);

        JPanel raiz = new JPanel(new BorderLayout());
        raiz.setBackground(Tema.FUNDO);
        raiz.add(criarCabecalho(), BorderLayout.NORTH);

        conteudo.setBackground(Tema.FUNDO);
        adicionarPagina("Urna", new PainelUrna(repositorio).comRolagem());
        adicionarPagina("Apuração", new PainelApuracao(repositorio).comRolagem());
        adicionarPagina("Educação e Cidadania", new PainelEducacao().comRolagem());
        adicionarPagina("Administração", new PainelAdministracao(repositorio).comRolagem());
        raiz.add(conteudo, BorderLayout.CENTER);
        raiz.add(criarRodape(), BorderLayout.SOUTH);
        setContentPane(raiz);

        repositorio.adicionarOuvinte(this::atualizarStatus);
        atualizarStatus();
        mostrar("Urna");
    }

    private void adicionarPagina(String nome, JComponent pagina) {
        conteudo.add(pagina, nome);
    }

    public void mostrar(String nome) {
        paginas.show(conteudo, nome);
        abas.forEach((n, b) -> b.setSelecionado(n.equals(nome)));
    }

    private JComponent criarCabecalho() {
        JPanel cab = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(Color.WHITE);
                g2.fillRect(0, 0, getWidth(), getHeight());
                // faixa colorida no topo: azul → ciano → verde
                int w = getWidth();
                g2.setPaint(new GradientPaint(0, 0, Tema.PRIMARIA, w / 2f, 0, Tema.CIANO));
                g2.fillRect(0, 0, w / 2, 4);
                g2.setPaint(new GradientPaint(w / 2f, 0, Tema.CIANO, w, 0, Tema.SUCESSO));
                g2.fillRect(w / 2, 0, w - w / 2, 4);
                g2.setColor(Tema.BORDA);
                g2.fillRect(0, getHeight() - 1, w, 1);
                g2.dispose();
            }
        };
        cab.setBorder(BorderFactory.createEmptyBorder(16, 32, 12, 32));

        // marca
        JPanel textos = Ui.transparente(new BorderLayout(0, 0));
        textos.add(Ui.rotulo("URNA CIDADÃ", Tema.sobrelinha(15), Tema.TINTA), BorderLayout.NORTH);
        textos.add(Ui.rotulo("Simulador educativo · UNIJORGE", Tema.fonte(Font.PLAIN, 12.5f), Tema.SUAVE), BorderLayout.CENTER);
        JPanel marca = Ui.transparente(new BorderLayout(12, 0));
        marca.add(Ui.selo(Icone.Tipo.ESCUDO, Color.WHITE, Tema.PRIMARIA, 40), BorderLayout.WEST);
        marca.add(textos, BorderLayout.CENTER);
        cab.add(marca, BorderLayout.WEST);

        // abas
        JPanel menu = Ui.transparente(new FlowLayout(FlowLayout.CENTER, 4, 0));
        String[][] itens = {{"Urna", "URNA"}, {"Apuração", "GRAFICO"}, {"Educação e Cidadania", "CHAPEU"}, {"Administração", "ENGRENAGEM"}};
        for (String[] item : itens) {
            Botao b = new Botao(item[0], Botao.Estilo.FANTASMA).margem(10, 16).tamanhoFonte(14.5f);
            b.setFont(Tema.fonte(Font.BOLD, 14.5f));
            b.addActionListener(e -> mostrar(item[0]));
            abas.put(item[0], b);
            menu.add(b);
        }
        JPanel centro = Ui.transparente(new GridBagLayout());
        centro.add(menu);
        cab.add(centro, BorderLayout.CENTER);

        JPanel direita = Ui.transparente(new GridBagLayout());
        direita.add(status);
        cab.add(direita, BorderLayout.EAST);
        return cab;
    }

    private JComponent criarRodape() {
        JPanel r = new JPanel(new BorderLayout());
        r.setBackground(Color.WHITE);
        r.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Tema.BORDA),
                BorderFactory.createEmptyBorder(9, 32, 9, 32)));
        r.add(Ui.rotulo("Simulação educativa com candidatos fictícios — sem vínculo com a Justiça Eleitoral.",
                Tema.fonte(Font.PLAIN, 12), Tema.SUAVE), BorderLayout.WEST);
        JLabel dir = Ui.rotulo("Projeto de Extensão · Ciência da Computação · UNIJORGE · 2026", Tema.fonte(Font.PLAIN, 12), Tema.SUAVE);
        r.add(dir, BorderLayout.EAST);
        return r;
    }

    private void atualizarStatus() {
        long ms = repositorio.getLatenciaMs();
        switch (repositorio.getEstado()) {
            case CONECTADO:
                status.definir("FIRESTORE" + (ms >= 0 ? "  " + ms + " ms" : ""), Tema.SUCESSO, Tema.SUCESSO_CLARO, Tema.SUCESSO);
                break;
            case DEMONSTRACAO:
                status.definir("MODO DEMONSTRAÇÃO", Tema.ALERTA, Tema.ALERTA_CLARO, Tema.ALERTA);
                break;
            case ERRO:
                status.definir("BANCO COM ERRO", Tema.PERIGO, Tema.PERIGO_CLARO, Tema.PERIGO);
                break;
            default:
                status.definir("CONECTANDO", Tema.ALERTA, Tema.ALERTA_CLARO, Tema.ALERTA);
        }
    }

    /** Ícone da janela desenhado em código (escudo branco em quadrado azul). */
    static Image iconeJanela(int tamanho) {
        BufferedImage img = new BufferedImage(tamanho, tamanho, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        Tema.suavizar(g);
        g.setColor(Tema.PRIMARIA);
        g.fillRoundRect(0, 0, tamanho, tamanho, tamanho / 3, tamanho / 3);
        int i = (int) (tamanho * 0.62);
        new Icone(Icone.Tipo.ESCUDO, i, Color.WHITE).paintIcon(null, g, (tamanho - i) / 2, (tamanho - i) / 2);
        g.dispose();
        return img;
    }
}
