package br.com.urnacidade.ui.componentes;

import javax.swing.JComponent;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;

/** "Pílula" com texto curto e bolinha colorida opcional (ex.: ● CONECTADO). */
public class Etiqueta extends JComponent {

    private String texto;
    private Color corTexto, corFundo, corBorda, corPonto;
    private Icone icone;
    private int larguraFixa;

    public Etiqueta(String texto, Color corTexto, Color corFundo) {
        this.texto = texto;
        this.corTexto = corTexto;
        this.corFundo = corFundo;
        setFont(Tema.sobrelinha(10.5f));
    }

    public Etiqueta ponto(Color c) { corPonto = c; atualizar(); return this; }
    public Etiqueta borda(Color c) { corBorda = c; repaint(); return this; }
    public Etiqueta largura(int l) { larguraFixa = l; atualizar(); return this; }

    public Etiqueta icone(Icone.Tipo t) { icone = new Icone(t, 13, corTexto); atualizar(); return this; }

    public void definir(String novoTexto, Color texto, Color fundo, Color ponto) {
        this.texto = novoTexto;
        this.corTexto = texto;
        this.corFundo = fundo;
        this.corPonto = ponto;
        if (icone != null) icone = icone.comCor(texto);
        atualizar();
    }

    private void atualizar() { revalidate(); repaint(); }

    @Override
    public Dimension getPreferredSize() {
        FontMetrics fm = getFontMetrics(getFont());
        int extra = (corPonto != null ? 14 : 0) + (icone != null ? 18 : 0);
        int w = Math.max(larguraFixa, fm.stringWidth(texto) + 24 + extra);
        return new Dimension(w, fm.getHeight() + 12);
    }

    @Override public Dimension getMaximumSize() { return getPreferredSize(); }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Tema.suavizar(g2);
        Dimension d = getPreferredSize();
        int w = Math.min(d.width, getWidth()), h = Math.min(d.height, getHeight());
        int y0 = (getHeight() - h) / 2;
        g2.setColor(corFundo);
        g2.fillRoundRect(0, y0, w, h, h, h);
        if (corBorda != null) {
            g2.setColor(corBorda);
            g2.drawRoundRect(0, y0, w - 1, h - 1, h, h);
        }
        int x = larguraFixa > 0 && corPonto == null && icone == null ? (w - g2.getFontMetrics(getFont()).stringWidth(texto)) / 2 : 12;
        if (corPonto != null) {
            g2.setColor(corPonto);
            g2.fillOval(x, y0 + h / 2 - 4, 8, 8);
            x += 14;
        }
        if (icone != null) {
            icone.paintIcon(this, g2, x, y0 + (h - 13) / 2);
            x += 18;
        }
        g2.setFont(getFont());
        g2.setColor(corTexto);
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(texto, x, y0 + (h - fm.getHeight()) / 2 + fm.getAscent());
        g2.dispose();
    }
}
