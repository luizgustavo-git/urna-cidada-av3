package br.com.urnacidade.ui;

import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.ImageOutputStream;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.Base64;

/**
 * Prepara a foto do candidato para ser guardada dentro do documento do Firestore.
 * A imagem é reduzida (máx. 360x450) e comprimida em JPEG, ficando bem abaixo
 * do limite de 1 MB por documento. Assim não é preciso um serviço de hospedagem.
 */
final class FotoUtil {

    private static final int MAX_L = 360, MAX_A = 450, MAX_BYTES = 180_000;

    private FotoUtil() { }

    static String paraBase64(BufferedImage original) throws Exception {
        double escala = Math.min(1.0, Math.min((double) MAX_L / original.getWidth(), (double) MAX_A / original.getHeight()));
        int w = Math.max(1, (int) Math.round(original.getWidth() * escala));
        int h = Math.max(1, (int) Math.round(original.getHeight() * escala));
        BufferedImage rgb = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = rgb.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.setColor(Color.WHITE);                // PNG transparente vira fundo branco
        g.fillRect(0, 0, w, h);
        g.drawImage(original, 0, 0, w, h, null);
        g.dispose();

        byte[] bytes = null;
        for (float qualidade = 0.88f; qualidade >= 0.4f; qualidade -= 0.12f) {
            bytes = jpeg(rgb, qualidade);
            if (bytes.length <= MAX_BYTES) break;
        }
        return "data:image/jpeg;base64," + Base64.getEncoder().encodeToString(bytes);
    }

    private static byte[] jpeg(BufferedImage img, float qualidade) throws Exception {
        ImageWriter writer = ImageIO.getImageWritersByFormatName("jpeg").next();
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (ImageOutputStream ios = ImageIO.createImageOutputStream(out)) {
            writer.setOutput(ios);
            ImageWriteParam p = writer.getDefaultWriteParam();
            p.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
            p.setCompressionQuality(qualidade);
            writer.write(null, new IIOImage(img, null, null), p);
        } finally {
            writer.dispose();
        }
        return out.toByteArray();
    }

    static BufferedImage deBase64(String dados) {
        try {
            byte[] bytes = Base64.getDecoder().decode(dados.substring(dados.indexOf(',') + 1));
            return ImageIO.read(new ByteArrayInputStream(bytes));
        } catch (Exception e) {
            return null;
        }
    }

    /** Recorta a imagem no formato pedido (como "cover" no CSS), para a prévia. */
    static BufferedImage recortar(BufferedImage img, int w, int h) {
        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = out.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        double esc = Math.max((double) w / img.getWidth(), (double) h / img.getHeight());
        int iw = (int) (img.getWidth() * esc), ih = (int) (img.getHeight() * esc);
        g.drawImage(img, (w - iw) / 2, (h - ih) / 3, iw, ih, null);
        g.dispose();
        return out;
    }
}
