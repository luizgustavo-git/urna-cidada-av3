package br.com.urnacidade.ui.componentes;

import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;

/** Painel com cantos arredondados, borda fina e sombra suave. */
public class Cartao extends JPanel {

    private Color fundo = Tema.SUPERFICIE;
    private Color borda = Tema.BORDA;
    private int raio = 18;
    private boolean sombra = true;

    public Cartao(LayoutManager layout) {
        super(layout);
        setOpaque(false);
        setBorder(new EmptyBorder(22, 24, 24, 24));
    }

    public Cartao fundo(Color c) { fundo = c; repaint(); return this; }
    public Cartao borda(Color c) { borda = c; repaint(); return this; }
    public Cartao raio(int r) { raio = r; return this; }
    public Cartao semSombra() { sombra = false; return this; }
    public Cartao margem(int cima, int lados, int baixo) { setBorder(new EmptyBorder(cima, lados, baixo, lados)); return this; }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Tema.suavizar(g2);
        int w = getWidth(), h = getHeight();
        if (sombra) {
            g2.setColor(new Color(15, 23, 42, 7));
            g2.fillRoundRect(0, 3, w, h - 3, raio + 2, raio + 2);
            g2.setColor(new Color(15, 23, 42, 9));
            g2.fillRoundRect(0, 1, w, h - 2, raio, raio);
        }
        g2.setColor(fundo);
        g2.fillRoundRect(0, 0, w - 1, h - 3, raio, raio);
        if (borda != null) {
            g2.setColor(borda);
            g2.drawRoundRect(0, 0, w - 1, h - 3, raio, raio);
        }
        g2.dispose();
    }
}
