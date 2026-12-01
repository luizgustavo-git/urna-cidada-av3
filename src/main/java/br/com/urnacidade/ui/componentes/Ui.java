package br.com.urnacidade.ui.componentes;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;

/** Atalhos para criar textos e agrupamentos com o visual padrão. */
public final class Ui {

    private Ui() { }

    public static JLabel rotulo(String texto, Font fonte, Color cor) {
        JLabel l = new JLabel(texto);
        l.setFont(fonte);
        l.setForeground(cor);
        return l;
    }

    public static JLabel sobrelinha(String texto) {
        return rotulo(texto.toUpperCase(), Tema.sobrelinha(11.5f), Tema.DESTAQUE);
    }

    public static JLabel sobrelinha(String texto, Color cor) {
        return rotulo(texto.toUpperCase(), Tema.sobrelinha(11.5f), cor);
    }

    public static Paragrafo paragrafo(String texto) {
        return new Paragrafo(texto, Tema.fonte(Font.PLAIN, 15), Tema.SUAVE);
    }

    public static Paragrafo paragrafo(String texto, float tamanho, Color cor) {
        return new Paragrafo(texto, Tema.fonte(Font.PLAIN, tamanho), cor);
    }

    /** Linha horizontal com componentes alinhados à esquerda. */
    public static JPanel linha(int espaco, Component... itens) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, espaco, 0));
        p.setOpaque(false);
        for (Component c : itens) p.add(c);
        return p;
    }

    /** Linha com um componente à esquerda e outro à direita. */
    public static JPanel extremos(Component esquerda, Component direita) {
        JPanel p = new JPanel(new BorderLayout(12, 0));
        p.setOpaque(false);
        if (esquerda != null) p.add(esquerda, BorderLayout.CENTER);
        if (direita != null) p.add(direita, BorderLayout.EAST);
        return p;
    }

    public static JPanel coluna(int espaco) {
        JPanel p = new JPanel(new ColunaLayout(espaco));
        p.setOpaque(false);
        return p;
    }

    public static JPanel transparente(java.awt.LayoutManager lm) {
        JPanel p = new JPanel(lm);
        p.setOpaque(false);
        return p;
    }

    /** Ícone dentro de um quadrado arredondado colorido. */
    public static JComponent selo(Icone.Tipo tipo, Color cor, Color fundo, int tamanho) {
        return new JComponent() {
            {
                setPreferredSize(new java.awt.Dimension(tamanho, tamanho));
                setMinimumSize(getPreferredSize());
                setMaximumSize(getPreferredSize());
            }
            @Override protected void paintComponent(java.awt.Graphics g) {
                java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
                Tema.suavizar(g2);
                g2.setColor(fundo);
                g2.fillRoundRect(0, 0, tamanho, tamanho, tamanho / 3, tamanho / 3);
                int i = (int) (tamanho * 0.56);
                new Icone(tipo, i, cor).paintIcon(this, g2, (tamanho - i) / 2, (tamanho - i) / 2);
                g2.dispose();
            }
        };
    }

    public static JComponent espaco(int altura) {
        return (JComponent) Box.createVerticalStrut(altura);
    }

    public static JComponent espacoH(int largura) {
        return (JComponent) Box.createHorizontalStrut(largura);
    }

    public static void margem(JComponent c, int cima, int esq, int baixo, int dir) {
        c.setBorder(BorderFactory.createEmptyBorder(cima, esq, baixo, dir));
    }
}
