package br.com.urnacidade.ui.componentes;

import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Insets;
import java.awt.LayoutManager;
import java.util.ArrayList;
import java.util.List;

/**
 * Grade responsiva: usa até "colunas" colunas, mas reduz o número quando a
 * largura não comporta a largura mínima. Itens da mesma linha ficam com a mesma altura.
 */
public class GradeLayout implements LayoutManager {

    private final int colunas, larguraMinima, espacoH, espacoV;

    public GradeLayout(int colunas, int larguraMinima, int espacoH, int espacoV) {
        this.colunas = colunas;
        this.larguraMinima = larguraMinima;
        this.espacoH = espacoH;
        this.espacoV = espacoV;
    }

    private int colunasPara(int largura) {
        int c = Math.max(1, (largura + espacoH) / (larguraMinima + espacoH));
        return Math.min(colunas, c);
    }

    private List<Component> visiveis(Container p) {
        List<Component> l = new ArrayList<>();
        for (Component c : p.getComponents()) if (c.isVisible()) l.add(c);
        return l;
    }

    @Override
    public Dimension preferredLayoutSize(Container p) {
        Insets in = p.getInsets();
        int largura = p.getWidth() > 0 ? p.getWidth() - in.left - in.right
                : colunas * larguraMinima + (colunas - 1) * espacoH;
        int[] alturas = alturasLinhas(p, largura);
        int total = 0;
        for (int h : alturas) total += h;
        total += Math.max(0, alturas.length - 1) * espacoV;
        return new Dimension(largura + in.left + in.right, total + in.top + in.bottom);
    }

    private int[] alturasLinhas(Container p, int largura) {
        List<Component> itens = visiveis(p);
        int cols = colunasPara(largura);
        int lc = (largura - (cols - 1) * espacoH) / cols;
        int linhas = (itens.size() + cols - 1) / cols;
        int[] alturas = new int[linhas];
        for (int i = 0; i < itens.size(); i++) {
            alturas[i / cols] = Math.max(alturas[i / cols], Medidas.alturaPara(itens.get(i), lc));
        }
        return alturas;
    }

    @Override
    public void layoutContainer(Container p) {
        Insets in = p.getInsets();
        int largura = p.getWidth() - in.left - in.right;
        List<Component> itens = visiveis(p);
        int cols = colunasPara(largura);
        int lc = (largura - (cols - 1) * espacoH) / cols;
        int[] alturas = alturasLinhas(p, largura);
        int y = in.top;
        for (int linha = 0; linha < alturas.length; linha++) {
            for (int col = 0; col < cols; col++) {
                int i = linha * cols + col;
                if (i >= itens.size()) break;
                itens.get(i).setBounds(in.left + col * (lc + espacoH), y, lc, alturas[linha]);
            }
            y += alturas[linha] + espacoV;
        }
    }

    @Override public Dimension minimumLayoutSize(Container p) { return new Dimension(0, 0); }
    @Override public void addLayoutComponent(String n, Component c) { }
    @Override public void removeLayoutComponent(Component c) { }
}
