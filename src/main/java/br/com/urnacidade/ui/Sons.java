package br.com.urnacidade.ui;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineEvent;
import javax.sound.sampled.SourceDataLine;
import java.awt.Toolkit;
import java.io.File;

/**
 * Sons da urna. Se existir um arquivo .wav com o mesmo nome na pasta "sons"
 * (ex.: sons/fim.wav), ele é usado; senão o som é sintetizado pelo programa.
 *
 * Arquivos aceitos: tecla.wav, candidato.wav, confirma.wav, fim.wav, erro.wav
 */
public final class Sons {

    private static volatile boolean ligado = true;

    private Sons() { }

    public static boolean isLigado() { return ligado; }
    public static void setLigado(boolean l) { ligado = l; }

    /** Bipe curto a cada tecla. */
    public static void tecla() { tocar("tecla", new int[]{1200}, 55, 0, 1.0); }

    /** Sonzinho quando a foto e o nome do candidato aparecem na tela. */
    public static void candidato() { tocar("candidato", new int[]{880, 1175}, 70, 10, 0.55); }

    /** Confirmação de um cargo (passa para o próximo). */
    public static void confirma() { tocar("confirma", new int[]{980, 1320}, 90, 15, 1.0); }

    /** Som de "FIM": trinado característico do fim da votação. */
    public static void fim() {
        tocar("fim", new int[]{1046, 1318, 1046, 1318, 1046, 1318, 1046, 1568}, 95, 8, 1.0);
    }

    /** Aviso de ação inválida. */
    public static void erro() { tocar("erro", new int[]{330, 260}, 110, 20, 1.0); }

    private static void tocar(String nome, int[] frequencias, int duracaoMs, int pausaMs, double volume) {
        if (!ligado) return;
        File arquivo = new File(br.com.urnacidade.Pastas.localizar("sons"), nome + ".wav");
        Thread t = new Thread(() -> {
            if (arquivo.isFile() && tocarArquivo(arquivo)) return;
            sintetizar(frequencias, duracaoMs, pausaMs, volume);
        }, "som-urna");
        t.setDaemon(true);
        t.start();
    }

    private static boolean tocarArquivo(File arquivo) {
        try {
            AudioInputStream audio = AudioSystem.getAudioInputStream(arquivo);
            Clip clip = AudioSystem.getClip();
            clip.addLineListener(e -> { if (e.getType() == LineEvent.Type.STOP) clip.close(); });
            clip.open(audio);
            clip.start();
            return true;
        } catch (Exception e) {
            return false;   // arquivo inválido: usa o som sintetizado
        }
    }

    private static void sintetizar(int[] frequencias, int duracaoMs, int pausaMs, double volume) {
        float taxa = 44100f;
        AudioFormat formato = new AudioFormat(taxa, 16, 1, true, false);
        try (SourceDataLine linha = AudioSystem.getSourceDataLine(formato)) {
            linha.open(formato);
            linha.start();
            for (int hz : frequencias) {
                int amostras = (int) (taxa * duracaoMs / 1000);
                byte[] buf = new byte[(amostras + (int) (taxa * pausaMs / 1000)) * 2];
                for (int i = 0; i < amostras; i++) {
                    double env = Math.min(1, Math.min(i / 200.0, (amostras - i) / 400.0));
                    short s = (short) (7000 * volume * env * Math.sin(2 * Math.PI * hz * i / taxa));
                    buf[2 * i] = (byte) s;
                    buf[2 * i + 1] = (byte) (s >> 8);
                }
                linha.write(buf, 0, buf.length);
            }
            linha.drain();
        } catch (Exception e) {
            Toolkit.getDefaultToolkit().beep();
        }
    }
}
