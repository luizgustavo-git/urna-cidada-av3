package br.com.urnacidade.ui.componentes;

import br.com.urnacidade.modelo.Candidato;

import javax.imageio.ImageIO;
import javax.swing.JComponent;
import javax.swing.SwingWorker;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Shape;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.net.URI;
import java.net.URLConnection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Foto do candidato, carregada em segundo plano (com cache).
 * Sem foto, mostra as iniciais num fundo colorido.
 */
public class Avatar extends JComponent {

    private static final Map<String, BufferedImage> CACHE = new ConcurrentHashMap<>();
    private static final Color[] PALETA = {
        new Color(0x1E3A8A), new Color(0x0E7490), new Color(0x7C3AED), new Color(0xBE185D),
        new Color(0x047857), new Color(0xB45309), new Color(0x4338CA), new Color(0x0F766E)
    };

    private Candidato candidato;
    private BufferedImage imagem;
    private final int raio;

    public Avatar(int largura, int altura, int raio) {
        this.raio = raio;
        setPreferredSize(new Dimension(largura, altura));
        setMinimumSize(getPreferredSize());
        setMaximumSize(getPreferredSize());
    }

    public void setCandidato(Candidato c) {
        candidato = c;
        imagem = null;
        repaint();
        if (c == null) return;
        String chave = chave(c);
        BufferedImage emCache = CACHE.get(chave);
        if (emCache != null) { imagem = emCache; repaint(); return; }
        if (SEM_FOTO.contains(chave)) return;
        new SwingWorker<BufferedImage, Void>() {
            @Override protected BufferedImage doInBackground() { return carregar(c); }
            @Override protected void done() {
                try {
                    BufferedImage img = get();
                    if (img == null) { SEM_FOTO.add(chave); return; }
                    CACHE.put(chave, img);
                    if (candidato == c) { imagem = img; repaint(); }
                } catch (Exception ignorado) { /* fica com as iniciais */ }
            }
        }.execute();
    }

    private static final java.util.Set<String> SEM_FOTO = ConcurrentHashMap.newKeySet();

    private static String chave(Candidato c) {
        String foto = c.getFoto() == null ? "" : c.getFoto();
        return c.getIdDocumento() + "|" + foto.length() + "|" + foto.hashCode();
    }

    /** Limpa o cache (usado depois de trocar a foto de um candidato). */
    public static void limparCache() { CACHE.clear(); SEM_FOTO.clear(); }

    /**
     * Procura a foto do candidato, nesta ordem:
     *  1. imagem salva no próprio Firestore (campo foto = "data:image/...;base64,...");
     *  2. link https no campo foto;
     *  3. arquivo na pasta "fotos": fotos/deputado_1234.jpg, fotos/1234.png etc.
     */
    public static BufferedImage carregar(Candidato c) {
        String foto = c.getFoto() == null ? "" : c.getFoto().trim();
        try {
            if (foto.startsWith("data:image")) {
                byte[] bytes = java.util.Base64.getDecoder().decode(foto.substring(foto.indexOf(',') + 1));
                return ImageIO.read(new java.io.ByteArrayInputStream(bytes));
            }
            if (foto.startsWith("https://")) {
                URLConnection con = URI.create(foto).toURL().openConnection();
                con.setConnectTimeout(4000);
                con.setReadTimeout(6000);
                try (var in = con.getInputStream()) {
                    BufferedImage img = ImageIO.read(in);
                    if (img != null) return img;
                }
            }
        } catch (Exception ignorado) { /* tenta a pasta local */ }
        java.io.File f = arquivoLocal(c);
        if (f != null) {
            try { return ImageIO.read(f); } catch (Exception ignorado) { }
        }
        return null;
    }

    /** Arquivo da pasta "fotos" para o candidato (deputado_1234.jpg, 1234.png...), ou null. */
    public static java.io.File arquivoLocal(Candidato c) {
        String[] nomes = { c.getIdDocumento(), c.getCargo().getPrefixoDocumento() + "_" + c.getNumero(), c.getNumero() };
        for (String nome : nomes) {
            for (String ext : new String[]{".jpg", ".jpeg", ".png"}) {
                java.io.File f = new java.io.File(br.com.urnacidade.Pastas.localizar("fotos"), nome + ext);
                if (f.isFile()) return f;
            }
        }
        return null;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Tema.suavizar(g2);
        int w = Math.min(getWidth(), getPreferredSize().width), h = Math.min(getHeight(), getPreferredSize().height);
        Shape forma = new RoundRectangle2D.Double(0, 0, w, h, raio, raio);
        if (candidato == null) {
            g2.setColor(new Color(0xEEF2F7));
            g2.fill(forma);
            g2.setColor(Tema.BORDA_FORTE);
            g2.draw(new RoundRectangle2D.Double(0.5, 0.5, w - 1, h - 1, raio, raio));
            new Icone(Icone.Tipo.PESSOAS, Math.min(w, h) / 3, Tema.BORDA_FORTE)
                    .paintIcon(this, g2, (w - Math.min(w, h) / 3) / 2, (h - Math.min(w, h) / 3) / 2);
        } else if (imagem != null) {
            g2.setClip(forma);
            double escala = Math.max((double) w / imagem.getWidth(), (double) h / imagem.getHeight());
            int iw = (int) (imagem.getWidth() * escala), ih = (int) (imagem.getHeight() * escala);
            g2.setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION, java.awt.RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g2.drawImage(imagem, (w - iw) / 2, (h - ih) / 3, iw, ih, null);
        } else {
            Color base = PALETA[Math.abs(candidato.getNome().hashCode()) % PALETA.length];
            g2.setPaint(new java.awt.GradientPaint(0, 0, Tema.misturar(base, Color.WHITE, 0.15), w, h, base));
            g2.fill(forma);
            g2.setColor(Color.WHITE);
            g2.setFont(Tema.fonte(Font.BOLD, Math.min(w, h) * 0.36f));
            FontMetrics fm = g2.getFontMetrics();
            String ini = candidato.getIniciais();
            g2.drawString(ini, (w - fm.stringWidth(ini)) / 2, (h - fm.getHeight()) / 2 + fm.getAscent());
        }
        g2.dispose();
    }
}
