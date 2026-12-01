package br.com.urnacidade.ui.componentes;

import javax.swing.JTextArea;
import javax.swing.plaf.TextUI;
import javax.swing.text.View;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Insets;

/** Texto de várias linhas que quebra automaticamente conforme a largura. */
public class Paragrafo extends JTextArea implements AlturaPorLargura {

    private final int larguraSugerida;

    public Paragrafo(String texto, Font fonte, Color cor) {
        this(texto, fonte, cor, 420);
    }

    public Paragrafo(String texto, Font fonte, Color cor, int larguraSugerida) {
        super();
        // cursor de texto que nunca rola a página (senão a tela "pula" ao abrir)
        setCaret(new javax.swing.text.DefaultCaret() {
            @Override protected void adjustVisibility(java.awt.Rectangle r) { }
        });
        setText(texto);
        this.larguraSugerida = larguraSugerida;
        setFont(fonte);
        setForeground(cor);
        setLineWrap(true);
        setWrapStyleWord(true);
        setEditable(false);
        setFocusable(false);
        setOpaque(false);
        setBorder(null);
        setHighlighter(null);
        setCursor(null);
    }

    @Override
    public int alturaPara(int largura) {
        TextUI ui = getUI();
        Insets in = getInsets();
        if (ui == null || largura <= 0) return getFontMetrics(getFont()).getHeight();
        View raiz = ui.getRootView(this);
        raiz.setSize(Math.max(1, largura - in.left - in.right), Integer.MAX_VALUE);
        return (int) Math.ceil(raiz.getPreferredSpan(View.Y_AXIS)) + in.top + in.bottom;
    }

    @Override
    public Dimension getPreferredSize() {
        int largura = getWidth() > 0 ? getWidth() : larguraSugerida;
        return new Dimension(largura, alturaPara(largura));
    }

    @Override
    public Dimension getMinimumSize() { return new Dimension(40, 10); }
}
