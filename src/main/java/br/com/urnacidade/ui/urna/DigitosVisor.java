package br.com.urnacidade.ui.urna;

import br.com.urnacidade.ui.componentes.Tema;

import javax.swing.JComponent;
import javax.swing.Timer;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;

/** Quadradinhos do número do candidato, com cursor piscando no próximo dígito. */
public class DigitosVisor extends JComponent {

    private static final int LARG = 50, ALT = 62, ESPACO = 10;

    private int quantidade = 4;
    private String digitos = "";
    private boolean cursorVisivel = true;

    public DigitosVisor() {
        new Timer(530, e -> { cursorVisivel = !cursorVisivel; repaint(); }).start();
        setFont(Tema.mono(Font.BOLD, 36));
    }

    public void definir(int quantidade, String digitos) {
        this.quantidade = quantidade;
        this.digitos = digitos;
        cursorVisivel = true;
        revalidate();
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(quantidade * LARG + (quantidade - 1) * ESPACO, ALT);
    }

    @Override public Dimension getMinimumSize() { return getPreferredSize(); }
    @Override public Dimension getMaximumSize() { return getPreferredSize(); }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Tema.suavizar(g2);
        g2.setFont(getFont());
        FontMetrics fm = g2.getFontMetrics();
        for (int i = 0; i < quantidade; i++) {
            int x = i * (LARG + ESPACO);
            boolean preenchido = i < digitos.length();
            boolean atual = i == digitos.length();
            g2.setColor(preenchido ? Color.WHITE : new Color(0xF4F7FB));
            g2.fillRoundRect(x, 0, LARG, ALT, 10, 10);
            g2.setColor(atual ? Tema.PRIMARIA : preenchido ? new Color(0x94A3B8) : Tema.BORDA_FORTE);
            g2.setStroke(new java.awt.BasicStroke(atual ? 2.2f : 1.4f));
            g2.drawRoundRect(x, 0, LARG - 1, ALT - 1, 10, 10);
            if (preenchido) {
                String d = String.valueOf(digitos.charAt(i));
                g2.setColor(Tema.TINTA);
                g2.drawString(d, x + (LARG - fm.stringWidth(d)) / 2, (ALT - fm.getHeight()) / 2 + fm.getAscent());
            } else if (atual && cursorVisivel) {
                g2.setColor(Tema.PRIMARIA);
                g2.fillRoundRect(x + LARG / 2 - 9, ALT - 16, 18, 3, 3, 3);
            }
        }
        g2.dispose();
    }
}
