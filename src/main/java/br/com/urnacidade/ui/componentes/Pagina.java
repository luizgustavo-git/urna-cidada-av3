package br.com.urnacidade.ui.componentes;

import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.Scrollable;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Insets;
import java.awt.LayoutManager;
import java.awt.Rectangle;

/**
 * Página rolável com conteúdo centralizado e largura máxima, como num site.
 * O texto quebra conforme o tamanho da janela.
 */
public class Pagina extends JPanel implements Scrollable {

    private final JPanel conteudo;

    public Pagina(int larguraMaxima) {
        conteudo = new JPanel(new ColunaLayout(28));
        conteudo.setOpaque(false);
        setBackground(Tema.FUNDO);
        setBorder(new EmptyBorder(36, 32, 48, 32));
        setLayout(new Centralizado(larguraMaxima));
        add(conteudo);
    }

    public JPanel getConteudo() { return conteudo; }

    public JScrollPane comRolagem() {
        JScrollPane sp = new JScrollPane(this);
        sp.setBorder(null);
        sp.getViewport().setBackground(Tema.FUNDO);
        sp.getVerticalScrollBar().setUnitIncrement(28);
        sp.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        return sp;
    }

    @Override
    public void setBounds(int x, int y, int w, int h) {
        boolean mudouLargura = w != getWidth();
        super.setBounds(x, y, w, h);
        if (mudouLargura) SwingUtilities.invokeLater(this::revalidate);
    }

    @Override public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
    @Override public int getScrollableUnitIncrement(Rectangle r, int o, int d) { return 28; }
    @Override public int getScrollableBlockIncrement(Rectangle r, int o, int d) { return r.height - 60; }
    @Override public boolean getScrollableTracksViewportWidth() { return true; }

    @Override
    public boolean getScrollableTracksViewportHeight() {
        return getParent() != null && getParent().getHeight() > getPreferredSize().height;
    }

    /** Layout que centraliza um único filho com largura máxima. */
    private static class Centralizado implements LayoutManager {
        private final int maximo;
        Centralizado(int maximo) { this.maximo = maximo; }

        private int largura(Container p) {
            Insets in = p.getInsets();
            int disponivel = (p.getWidth() > 0 ? p.getWidth() : maximo + in.left + in.right) - in.left - in.right;
            return Math.min(maximo, disponivel);
        }

        @Override
        public Dimension preferredLayoutSize(Container p) {
            Insets in = p.getInsets();
            Component c = p.getComponent(0);
            int w = largura(p);
            return new Dimension(w + in.left + in.right, Medidas.alturaPara(c, w) + in.top + in.bottom);
        }

        @Override
        public void layoutContainer(Container p) {
            Insets in = p.getInsets();
            Component c = p.getComponent(0);
            int w = largura(p);
            int x = in.left + (p.getWidth() - in.left - in.right - w) / 2;
            c.setBounds(x, in.top, w, Medidas.alturaPara(c, w));
        }

        @Override public Dimension minimumLayoutSize(Container p) { return new Dimension(0, 0); }
        @Override public void addLayoutComponent(String n, Component c) { }
        @Override public void removeLayoutComponent(Component c) { }
    }
}
