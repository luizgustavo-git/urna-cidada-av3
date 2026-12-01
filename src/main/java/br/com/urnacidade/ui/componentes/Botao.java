package br.com.urnacidade.ui.componentes;

import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.border.EmptyBorder;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;

/** Botão arredondado com estados de hover, pressionado e desabilitado. */
public class Botao extends JButton {

    public enum Estilo { PRIMARIO, SECUNDARIO, FANTASMA, PERIGO, PERIGO_SUAVE, SUCESSO }

    private Color fundo, fundoHover, borda, texto;
    private int raio = 12;
    private boolean selecionado;

    public Botao(String rotulo, Estilo estilo) {
        super(rotulo);
        setFont(Tema.fonte(Font.BOLD, 13.5f));
        setContentAreaFilled(false);
        setFocusPainted(false);
        setBorderPainted(false);
        setRolloverEnabled(true);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setBorder(new EmptyBorder(11, 18, 11, 18));
        setIconTextGap(8);
        aplicar(estilo);
    }

    public Botao(String rotulo, Estilo estilo, Icone.Tipo icone) {
        this(rotulo, estilo);
        setIcon(new Icone(icone, 16, texto));
    }

    public void aplicar(Estilo estilo) {
        switch (estilo) {
            case PRIMARIO: cores(Tema.PRIMARIA, Tema.PRIMARIA_HOVER, null, Color.WHITE); break;
            case SUCESSO: cores(Tema.SUCESSO, Tema.SUCESSO.darker(), null, Color.WHITE); break;
            case PERIGO: cores(Tema.PERIGO, Tema.PERIGO.darker(), null, Color.WHITE); break;
            case PERIGO_SUAVE: cores(Color.WHITE, Tema.PERIGO_CLARO, Tema.alfa(Tema.PERIGO, 70), Tema.PERIGO); break;
            case FANTASMA: cores(null, Tema.PRIMARIA_CLARA, null, Tema.TEXTO); break;
            default: cores(Color.WHITE, new Color(0xF1F5F9), Tema.BORDA_FORTE, Tema.TINTA);
        }
    }

    public Botao cores(Color fundo, Color fundoHover, Color borda, Color texto) {
        this.fundo = fundo;
        this.fundoHover = fundoHover;
        this.borda = borda;
        this.texto = texto;
        setForeground(texto);
        if (getIcon() instanceof Icone) setIcon(((Icone) getIcon()).comCor(texto));
        repaint();
        return this;
    }

    public Botao raio(int r) { raio = r; return this; }
    public Botao margem(int v, int h) { setBorder(new EmptyBorder(v, h, v, h)); return this; }
    public Botao tamanhoFonte(float t) { setFont(getFont().deriveFont(t)); return this; }

    /** Usado nas abas do menu para marcar a página atual. */
    public void setSelecionado(boolean s) {
        selecionado = s;
        setForeground(s ? Tema.PRIMARIA : texto);
        repaint();
    }

    @Override
    public void setIcon(Icon icon) { super.setIcon(icon); }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Tema.suavizar(g2);
        Color c = selecionado ? Tema.PRIMARIA_CLARA : fundo;
        if (isEnabled() && getModel().isRollover() && !selecionado && fundoHover != null) c = fundoHover;
        if (isEnabled() && getModel().isPressed() && c != null) c = Tema.misturar(c, Color.BLACK, 0.12);
        if (!isEnabled() && c != null) c = Tema.misturar(c, Color.WHITE, 0.45);
        if (c != null) {
            g2.setColor(c);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), raio, raio);
        }
        if (borda != null) {
            g2.setColor(borda);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, raio, raio);
        }
        g2.dispose();
        super.paintComponent(g);
    }
}
