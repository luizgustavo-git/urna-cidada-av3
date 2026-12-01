package br.com.urnacidade.ui.componentes;

import java.awt.Component;
import java.awt.Container;

/** Utilitário para calcular a altura de um componente para uma largura fixa. */
public final class Medidas {
    private Medidas() { }

    public static int alturaPara(Component c, int largura) {
        if (c instanceof AlturaPorLargura) return ((AlturaPorLargura) c).alturaPara(largura);
        if (c instanceof Container && largura > 0 && c.getWidth() != largura) {
            c.setSize(largura, Math.max(c.getHeight(), 1));
        }
        return c.getPreferredSize().height;
    }
}
