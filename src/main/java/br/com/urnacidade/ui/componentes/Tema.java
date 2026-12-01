package br.com.urnacidade.ui.componentes;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.RenderingHints;
import java.awt.font.TextAttribute;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/** Paleta de cores e tipografia usadas em todo o aplicativo. */
public final class Tema {

    private Tema() { }

    // Superfícies
    public static final Color FUNDO = new Color(0xF3F6FA);
    public static final Color SUPERFICIE = Color.WHITE;
    public static final Color BORDA = new Color(0xE2E8F0);
    public static final Color BORDA_FORTE = new Color(0xCBD5E1);

    // Texto
    public static final Color TINTA = new Color(0x0B1A33);
    public static final Color TEXTO = new Color(0x334155);
    public static final Color SUAVE = new Color(0x64748B);

    // Marca
    public static final Color PRIMARIA = new Color(0x1E3A8A);
    public static final Color PRIMARIA_HOVER = new Color(0x1D4ED8);
    public static final Color PRIMARIA_CLARA = new Color(0xEAF0FC);
    public static final Color DESTAQUE = new Color(0x0284C7);
    public static final Color CIANO = new Color(0x0EA5A4);

    // Estados
    public static final Color SUCESSO = new Color(0x16A34A);
    public static final Color SUCESSO_CLARO = new Color(0xE7F8EE);
    public static final Color ALERTA = new Color(0xD97706);
    public static final Color ALERTA_CLARO = new Color(0xFEF3C7);
    public static final Color PERIGO = new Color(0xDC2626);
    public static final Color PERIGO_CLARO = new Color(0xFDECEC);

    // Urna
    public static final Color URNA_CORPO = new Color(0x1E2A3D);
    public static final Color URNA_CORPO_ESCURO = new Color(0x111A2B);
    public static final Color TECLA = new Color(0x2A3A55);
    public static final Color TECLA_TOPO = new Color(0x34476A);
    public static final Color TECLA_BRANCO = new Color(0xF1F5F9);
    public static final Color TECLA_CORRIGE = new Color(0xE36A2E);
    public static final Color TECLA_CONFIRMA = new Color(0x15924C);
    public static final Color TELA = new Color(0xFBFCFE);

    private static final String FAMILIA = escolher("Segoe UI", "Inter", "Helvetica Neue", "DejaVu Sans", "SansSerif");
    private static final String FAMILIA_MONO = escolher("Cascadia Mono", "Consolas", "JetBrains Mono", "DejaVu Sans Mono", "Monospaced");

    private static String escolher(String... nomes) {
        Set<String> disponiveis = new HashSet<>(Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
        for (String n : nomes) if (disponiveis.contains(n)) return n;
        return nomes[nomes.length - 1];
    }

    public static Font fonte(int estilo, float tamanho) {
        return new Font(FAMILIA, estilo, 12).deriveFont(estilo, tamanho);
    }

    public static Font mono(int estilo, float tamanho) {
        return new Font(FAMILIA_MONO, estilo, 12).deriveFont(estilo, tamanho);
    }

    /** Texto pequeno em caixa alta com letras espaçadas (ex.: "AO VIVO"). */
    public static Font sobrelinha(float tamanho) {
        return fonte(Font.BOLD, tamanho).deriveFont(Map.of(TextAttribute.TRACKING, 0.14f));
    }

    /** Título grande com espaçamento levemente negativo. */
    public static Font titulo(float tamanho) {
        return fonte(Font.BOLD, tamanho).deriveFont(Map.of(TextAttribute.TRACKING, -0.02f));
    }

    public static Color misturar(Color a, Color b, double t) {
        return new Color(
                (int) Math.round(a.getRed() + (b.getRed() - a.getRed()) * t),
                (int) Math.round(a.getGreen() + (b.getGreen() - a.getGreen()) * t),
                (int) Math.round(a.getBlue() + (b.getBlue() - a.getBlue()) * t));
    }

    public static Color alfa(Color c, int alfa) {
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), alfa);
    }

    public static void suavizar(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
    }
}
