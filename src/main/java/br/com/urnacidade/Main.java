package br.com.urnacidade;

import br.com.urnacidade.dados.FirestoreRepositorio;
import br.com.urnacidade.dados.MemoriaRepositorio;
import br.com.urnacidade.dados.RepositorioUrna;
import br.com.urnacidade.ui.JanelaPrincipal;
import br.com.urnacidade.ui.componentes.Tema;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JWindow;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.UIManager;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;

/**
 * Ponto de entrada. Conecta ao Firebase; se não conseguir, oferece tentar de
 * novo ou abrir em modo demonstração (útil se faltar internet na oficina).
 * Use o argumento --demo para abrir direto no modo demonstração.
 */
public class Main {

    public static void main(String[] args) {
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignorado) { }

        boolean demo = args.length > 0 && args[0].equalsIgnoreCase("--demo");
        SwingUtilities.invokeLater(() -> {
            if (demo) abrirDemonstracao();
            else conectar();
        });
    }

    private static void conectar() {
        JWindow carregando = telaCarregando();
        carregando.setVisible(true);
        FirestoreRepositorio firestore = new FirestoreRepositorio();
        new SwingWorker<Void, Void>() {
            @Override protected Void doInBackground() throws Exception {
                firestore.iniciar();
                return null;
            }
            @Override protected void done() {
                carregando.dispose();
                try {
                    get();
                    new JanelaPrincipal(firestore).setVisible(true);
                } catch (Exception ex) {
                    Throwable causa = ex.getCause() != null ? ex.getCause() : ex;
                    perguntarAposFalha(causa);
                }
            }
        }.execute();
    }

    private static void perguntarAposFalha(Throwable causa) {
        String[] opcoes = {"Tentar novamente", "Abrir em modo demonstração", "Sair"};
        int r = JOptionPane.showOptionDialog(null,
                "Não foi possível conectar ao Firebase.\n\n" + causa.getMessage()
                        + "\n\nNo modo demonstração a urna funciona normalmente,\nmas os votos ficam só na memória deste computador.",
                "Urna Cidadã — conexão com o banco de dados",
                JOptionPane.DEFAULT_OPTION, JOptionPane.WARNING_MESSAGE, null, opcoes, opcoes[0]);
        if (r == 0) conectar();
        else if (r == 1) abrirDemonstracao();
        else System.exit(0);
    }

    private static void abrirDemonstracao() {
        RepositorioUrna memoria = new MemoriaRepositorio();
        try {
            memoria.iniciar();
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
        new JanelaPrincipal(memoria).setVisible(true);
    }

    private static JWindow telaCarregando() {
        JWindow w = new JWindow();
        JPanel p = new JPanel(new BorderLayout(0, 6));
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Tema.BORDA),
                BorderFactory.createEmptyBorder(28, 36, 28, 36)));
        JLabel titulo = new JLabel("URNA CIDADÃ");
        titulo.setFont(Tema.sobrelinha(18));
        titulo.setForeground(Tema.PRIMARIA);
        JLabel sub = new JLabel("Conectando ao Firebase Cloud Firestore…");
        sub.setFont(Tema.fonte(Font.PLAIN, 14));
        sub.setForeground(Tema.SUAVE);
        p.add(titulo, BorderLayout.NORTH);
        p.add(sub, BorderLayout.CENTER);
        w.setContentPane(p);
        w.pack();
        w.setLocationRelativeTo(null);
        return w;
    }
}
