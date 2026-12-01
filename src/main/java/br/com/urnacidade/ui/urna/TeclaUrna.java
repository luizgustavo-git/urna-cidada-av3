package br.com.urnacidade.ui.urna;

import br.com.urnacidade.ui.componentes.Tema;

import javax.swing.JButton;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;

/** Tecla física da urna: tem "profundidade" e afunda ao ser pressionada. */
public class TeclaUrna extends JButton {

    private final Color cor;
    private final Color corTexto;
    private final String rotulo;

    public TeclaUrna(String rotulo, Color cor, Color corTexto, float tamanhoFonte) {
        this.rotulo = rotulo;
        this.cor = cor;
        this.corTexto = corTexto;
        setFont(Tema.fonte(Font.BOLD, tamanhoFonte));
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setFocusable(false);
        setOpaque(false);
        setRolloverEnabled(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setPreferredSize(new Dimension(72, 54));
        getAccessibleContext().setAccessibleName(rotulo);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Tema.suavizar(g2);
        int w = getWidth(), h = getHeight(), raio = 12, prof = 4;
        boolean pressionada = getModel().isArmed() && getModel().isPressed();
        int desloc = pressionada ? prof - 1 : 0;

        // base (sombra/lateral da tecla)
        g2.setColor(Tema.misturar(cor, Color.BLACK, 0.45));
        g2.fillRoundRect(0, prof, w, h - prof, raio, raio);

        // face da tecla
        Color face = getModel().isRollover() ? Tema.misturar(cor, Color.WHITE, 0.08) : cor;
        g2.setPaint(new GradientPaint(0, desloc, Tema.misturar(face, Color.WHITE, 0.10),
                0, desloc + h - prof, Tema.misturar(face, Color.BLACK, 0.06)));
        g2.fillRoundRect(0, desloc, w, h - prof, raio, raio);
        g2.setColor(new Color(255, 255, 255, 28));
        g2.drawRoundRect(0, desloc, w - 1, h - prof - 1, raio, raio);

        g2.setFont(getFont());
        g2.setColor(corTexto);
        FontMetrics fm = g2.getFontMetrics();
        int tx = (w - fm.stringWidth(rotulo)) / 2;
        int ty = desloc + (h - prof - fm.getHeight()) / 2 + fm.getAscent();
        g2.drawString(rotulo, tx, ty);
        g2.dispose();
    }
}
