package br.com.urnacidade.ui.componentes;

import javax.swing.JComponent;
import javax.swing.Timer;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;

/** Barra horizontal arredondada que anima até o novo valor. */
public class BarraVotos extends JComponent {

    private double atual, alvo;
    private Color cor;
    private final Timer animacao;

    public BarraVotos(Color cor, int altura) {
        this.cor = cor;
        setPreferredSize(new Dimension(100, altura));
        animacao = new Timer(16, e -> {
            atual += (alvo - atual) * 0.18;
            if (Math.abs(alvo - atual) < 0.002) { atual = alvo; ((Timer) e.getSource()).stop(); }
            repaint();
        });
    }

    public void setCor(Color c) { cor = c; repaint(); }

    /** Valor entre 0 e 1. */
    public void setValor(double valor) {
        alvo = Math.max(0, Math.min(1, valor));
        if (!isShowing()) { atual = alvo; repaint(); return; }
        animacao.start();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Tema.suavizar(g2);
        int h = getHeight(), w = getWidth();
        g2.setColor(new Color(0xE9EEF5));
        g2.fillRoundRect(0, 0, w, h, h, h);
        int preenchido = (int) Math.round(w * atual);
        if (preenchido > 0) {
            g2.setColor(cor);
            g2.fillRoundRect(0, 0, Math.max(h, preenchido), h, h, h);
        }
        g2.dispose();
    }
}
