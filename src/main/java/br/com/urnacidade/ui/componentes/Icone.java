package br.com.urnacidade.ui.componentes;

import javax.swing.Icon;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.GeneralPath;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;

/** Ícones de linha desenhados com Java2D (sem arquivos de imagem). */
public class Icone implements Icon {

    public enum Tipo { ESCUDO, CHECK, X, BANCO, PULSO, SOM, MUDO, TROFEU, LAPIS, LIXEIRA, MAIS,
        INFO, ALERTA, LIVRO, PESSOAS, BALANCA, LUPA, MONITOR, CAMERA, CHAPEU, URNA, GRAFICO, ENGRENAGEM }

    private final Tipo tipo;
    private final int tamanho;
    private final Color cor;

    public Icone(Tipo tipo, int tamanho, Color cor) {
        this.tipo = tipo;
        this.tamanho = tamanho;
        this.cor = cor;
    }

    public Icone comCor(Color nova) { return new Icone(tipo, tamanho, nova); }

    @Override public int getIconWidth() { return tamanho; }
    @Override public int getIconHeight() { return tamanho; }

    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        Graphics2D g2 = (Graphics2D) g.create();
        Tema.suavizar(g2);
        g2.translate(x, y);
        double s = tamanho / 24.0;          // desenhado numa grade de 24x24
        g2.scale(s, s);
        g2.setColor(cor);
        g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        desenhar(g2);
        g2.dispose();
    }

    private void desenhar(Graphics2D g) {
        switch (tipo) {
            case ESCUDO: {
                Path2D p = new Path2D.Double();
                p.moveTo(12, 2.5); p.lineTo(20, 5.5); p.lineTo(20, 11);
                p.curveTo(20, 16, 16.5, 19.8, 12, 21.5);
                p.curveTo(7.5, 19.8, 4, 16, 4, 11); p.lineTo(4, 5.5); p.closePath();
                g.draw(p);
                linha(g, 8.5, 12, 11, 14.5); linha(g, 11, 14.5, 15.5, 9.5);
                break;
            }
            case CHECK: linha(g, 5, 12.5, 10, 17.5); linha(g, 10, 17.5, 19, 7); break;
            case X: linha(g, 6, 6, 18, 18); linha(g, 18, 6, 6, 18); break;
            case BANCO:
                g.draw(new Ellipse2D.Double(5, 3, 14, 5));
                linha(g, 5, 5.5, 5, 18.5); linha(g, 19, 5.5, 19, 18.5);
                g.drawArc(5, 9, 14, 5, 180, 180); g.drawArc(5, 16, 14, 5, 180, 180);
                break;
            case PULSO: {
                GeneralPath p = new GeneralPath();
                p.moveTo(2, 12); p.lineTo(6, 12); p.lineTo(9, 5); p.lineTo(14, 19); p.lineTo(17, 12); p.lineTo(22, 12);
                g.draw(p);
                break;
            }
            case SOM: case MUDO: {
                Path2D p = new Path2D.Double();
                p.moveTo(4, 9.5); p.lineTo(8, 9.5); p.lineTo(13, 5); p.lineTo(13, 19); p.lineTo(8, 14.5); p.lineTo(4, 14.5); p.closePath();
                g.draw(p);
                if (tipo == Tipo.SOM) { g.drawArc(12, 8, 6, 8, -60, 120); g.drawArc(12, 5, 10, 14, -60, 120); }
                else { linha(g, 16, 9.5, 21, 14.5); linha(g, 21, 9.5, 16, 14.5); }
                break;
            }
            case TROFEU:
                g.drawArc(6, 2, 12, 14, 180, 180); linha(g, 6, 4, 18, 4); linha(g, 6, 4, 6, 9); linha(g, 18, 4, 18, 9);
                g.drawArc(2, 5, 5, 6, 90, 180); g.drawArc(17, 5, 5, 6, 270, 180);
                linha(g, 12, 16, 12, 19); linha(g, 8, 20.5, 16, 20.5);
                break;
            case LAPIS: {
                Path2D p = new Path2D.Double();
                p.moveTo(16, 4); p.lineTo(20, 8); p.lineTo(8.5, 19.5); p.lineTo(4, 20); p.lineTo(4.5, 15.5); p.closePath();
                g.draw(p); linha(g, 13.5, 6.5, 17.5, 10.5);
                break;
            }
            case LIXEIRA:
                linha(g, 4, 6.5, 20, 6.5); linha(g, 9.5, 6.5, 9.5, 3.5); linha(g, 9.5, 3.5, 14.5, 3.5); linha(g, 14.5, 3.5, 14.5, 6.5);
                g.draw(new RoundRectangle2D.Double(6, 6.5, 12, 14, 3, 3)); linha(g, 10, 10.5, 10, 16.5); linha(g, 14, 10.5, 14, 16.5);
                break;
            case MAIS: linha(g, 12, 5, 12, 19); linha(g, 5, 12, 19, 12); break;
            case INFO:
                g.draw(new Ellipse2D.Double(3, 3, 18, 18)); linha(g, 12, 11, 12, 16.5); g.fill(new Ellipse2D.Double(10.8, 6.6, 2.4, 2.4));
                break;
            case ALERTA: {
                Path2D p = new Path2D.Double();
                p.moveTo(12, 3.5); p.lineTo(21.5, 20); p.lineTo(2.5, 20); p.closePath();
                g.draw(p); linha(g, 12, 9.5, 12, 14); g.fill(new Ellipse2D.Double(10.9, 15.8, 2.2, 2.2));
                break;
            }
            case LIVRO:
                g.draw(new RoundRectangle2D.Double(5, 3, 14, 18, 3, 3)); linha(g, 9, 3, 9, 21); linha(g, 12, 8, 16, 8); linha(g, 12, 11.5, 16, 11.5);
                break;
            case PESSOAS:
                g.draw(new Ellipse2D.Double(5, 4, 7, 7)); g.drawArc(2, 13, 13, 12, 0, 180);
                g.drawArc(13, 5, 6, 6, -90, 220); g.drawArc(14, 14, 8, 10, 0, 100);
                break;
            case BALANCA:
                linha(g, 12, 3, 12, 20); linha(g, 7, 20.5, 17, 20.5); linha(g, 4, 6.5, 20, 6.5);
                linha(g, 4, 6.5, 2, 12.5); linha(g, 4, 6.5, 6.5, 12.5); g.drawArc(1, 10, 6, 5, 180, 180);
                linha(g, 20, 6.5, 17.5, 12.5); linha(g, 20, 6.5, 22, 12.5); g.drawArc(17, 10, 6, 5, 180, 180);
                break;
            case LUPA: g.draw(new Ellipse2D.Double(4, 4, 12, 12)); linha(g, 14.5, 14.5, 20, 20); break;
            case MONITOR:
                g.draw(new RoundRectangle2D.Double(3, 4, 18, 12, 3, 3)); linha(g, 12, 16, 12, 20); linha(g, 8, 20, 16, 20);
                linha(g, 8.5, 10, 11, 12.5); linha(g, 11, 12.5, 15.5, 8);
                break;
            case CAMERA:
                linha(g, 3, 8, 3, 4); linha(g, 3, 4, 7, 4); linha(g, 17, 4, 21, 4); linha(g, 21, 4, 21, 8);
                linha(g, 3, 16, 3, 20); linha(g, 3, 20, 7, 20); linha(g, 21, 16, 21, 20); linha(g, 21, 20, 17, 20);
                g.draw(new Ellipse2D.Double(8.5, 7, 7, 7)); g.drawArc(7, 14, 10, 6, 0, 180);
                break;
            case CHAPEU: {
                Path2D p = new Path2D.Double();
                p.moveTo(2, 9.5); p.lineTo(12, 5); p.lineTo(22, 9.5); p.lineTo(12, 14); p.closePath();
                g.draw(p); linha(g, 6, 11.5, 6, 16); g.drawArc(6, 12, 12, 7, 180, 180); linha(g, 18, 11.5, 18, 15.5); linha(g, 22, 9.5, 22, 15);
                break;
            }
            case URNA:
                g.draw(new RoundRectangle2D.Double(3, 9, 18, 12, 3, 3)); linha(g, 8, 9, 8, 6); linha(g, 8, 6, 16, 3.5);
                linha(g, 16, 3.5, 16, 9); linha(g, 9, 15, 15, 15);
                break;
            case GRAFICO:
                linha(g, 4, 20, 20, 20); g.draw(new RoundRectangle2D.Double(5.5, 12, 3, 8, 1, 1));
                g.draw(new RoundRectangle2D.Double(10.5, 6, 3, 14, 1, 1)); g.draw(new RoundRectangle2D.Double(15.5, 9, 3, 11, 1, 1));
                break;
            case ENGRENAGEM:
                g.draw(new Ellipse2D.Double(8.5, 8.5, 7, 7));
                for (int i = 0; i < 8; i++) {
                    double a = Math.PI / 4 * i;
                    linha(g, 12 + Math.cos(a) * 6.5, 12 + Math.sin(a) * 6.5, 12 + Math.cos(a) * 9, 12 + Math.sin(a) * 9);
                }
                g.draw(new Ellipse2D.Double(5.5, 5.5, 13, 13));
                break;
            default:
        }
    }

    private static void linha(Graphics2D g, double x1, double y1, double x2, double y2) {
        g.draw(new java.awt.geom.Line2D.Double(x1, y1, x2, y2));
    }
}
