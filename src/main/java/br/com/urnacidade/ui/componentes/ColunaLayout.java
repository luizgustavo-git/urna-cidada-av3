package br.com.urnacidade.ui.componentes;

import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Insets;
import java.awt.LayoutManager;

/** Empilha os componentes na vertical, todos com a largura do contêiner. */
public class ColunaLayout implements LayoutManager {

    private final int espaco;

    public ColunaLayout(int espaco) { this.espaco = espaco; }

    @Override
    public Dimension preferredLayoutSize(Container p) {
        Insets in = p.getInsets();
        int largura = p.getWidth() > 0 ? p.getWidth() - in.left - in.right : larguraNatural(p);
        int altura = 0, n = 0, maior = 0;
        for (Component c : p.getComponents()) {
            if (!c.isVisible()) continue;
            altura += Medidas.alturaPara(c, largura);
            maior = Math.max(maior, c.getPreferredSize().width);
            n++;
        }
        altura += Math.max(0, n - 1) * espaco;
        return new Dimension(maior + in.left + in.right, altura + in.top + in.bottom);
    }

    private static int larguraNatural(Container p) {
        int maior = 0;
        for (Component c : p.getComponents()) if (c.isVisible()) maior = Math.max(maior, c.getPreferredSize().width);
        return maior;
    }

    @Override
    public void layoutContainer(Container p) {
        Insets in = p.getInsets();
        int largura = p.getWidth() - in.left - in.right;
        int y = in.top;
        for (Component c : p.getComponents()) {
            if (!c.isVisible()) continue;
            int h = Medidas.alturaPara(c, largura);
            c.setBounds(in.left, y, largura, h);
            y += h + espaco;
        }
    }

    @Override public Dimension minimumLayoutSize(Container p) { return new Dimension(0, 0); }
    @Override public void addLayoutComponent(String n, Component c) { }
    @Override public void removeLayoutComponent(Component c) { }
}
