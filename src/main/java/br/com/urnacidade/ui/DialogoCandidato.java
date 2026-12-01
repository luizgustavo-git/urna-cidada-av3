package br.com.urnacidade.ui;

import br.com.urnacidade.dados.RepositorioUrna;
import br.com.urnacidade.modelo.Candidato;
import br.com.urnacidade.modelo.Cargo;
import br.com.urnacidade.modelo.DeputadoFederal;
import br.com.urnacidade.modelo.Presidente;
import br.com.urnacidade.ui.componentes.Botao;
import br.com.urnacidade.ui.componentes.ColunaLayout;
import br.com.urnacidade.ui.componentes.Tema;
import br.com.urnacidade.ui.componentes.Ui;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Window;

/** Formulário para cadastrar ou editar um candidato. */
public class DialogoCandidato extends JDialog {

    private final RepositorioUrna repositorio;
    private final Candidato existente;
    private final JComboBox<Cargo> cargo = new JComboBox<>(Cargo.values());
    private final JTextField numero = campo(), nome = campo(), partido = campo(), extra = campo(), foto = campo(), descricao = campo();
    private final JLabel rotuloNumero = rotulo(""), rotuloExtra = rotulo("");
    private final JLabel erro = Ui.rotulo(" ", Tema.fonte(Font.PLAIN, 13), Tema.PERIGO);
    private final Botao salvar = new Botao("Salvar", Botao.Estilo.PRIMARIO);
    private final JLabel previa = new JLabel();
    private final JLabel infoFoto = Ui.rotulo(" ", Tema.fonte(Font.PLAIN, 12.5f), Tema.SUAVE);
    private String fotoEnviada = "";   // imagem escolhida no computador, em base64

    public DialogoCandidato(Window dono, RepositorioUrna repositorio, Candidato existente) {
        super(dono, existente == null ? "Novo candidato" : "Editar candidato", ModalityType.APPLICATION_MODAL);
        this.repositorio = repositorio;
        this.existente = existente;

        JPanel form = new JPanel(new ColunaLayout(6));
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createEmptyBorder(24, 28, 20, 28));
        form.add(Ui.rotulo(getTitle(), Tema.fonte(Font.BOLD, 21), Tema.TINTA));
        form.add(Ui.rotulo("Use apenas nomes e partidos fictícios.", Tema.fonte(Font.PLAIN, 13), Tema.SUAVE));
        form.add(Ui.espaco(6));

        cargo.setFont(Tema.fonte(Font.PLAIN, 14));
        cargo.setRenderer(new DefaultListCellRenderer() {
            @Override public Component getListCellRendererComponent(JList<?> l, Object v, int i, boolean s, boolean f) {
                super.getListCellRendererComponent(l, v, i, s, f);
                if (v instanceof Cargo) setText(((Cargo) v).getNome() + "  (" + ((Cargo) v).getDigitos() + " dígitos)");
                return this;
            }
        });
        ((AbstractDocument) numero.getDocument()).setDocumentFilter(new SomenteDigitos());
        cargo.addActionListener(e -> ajustarCargo());

        form.add(rotulo("Cargo"));
        form.add(cargo);
        form.add(rotuloNumero);
        form.add(numero);
        form.add(rotulo("Nome"));
        form.add(nome);
        form.add(rotulo("Partido (sigla fictícia)"));
        form.add(partido);
        form.add(rotuloExtra);
        form.add(extra);
        form.add(rotulo("Foto do candidato"));
        form.add(criarSeletorFoto());
        form.add(rotulo("…ou link https da imagem (opcional)"));
        form.add(foto);
        form.add(rotulo("Descrição (opcional)"));
        form.add(descricao);
        form.add(erro);

        if (existente != null) {
            cargo.setSelectedItem(existente.getCargo());
            numero.setText(existente.getNumero());
            nome.setText(existente.getNome());
            partido.setText(existente.getPartido());
            if (existente.getFoto().startsWith("data:image")) fotoEnviada = existente.getFoto();
            else foto.setText(existente.getFoto());
            descricao.setText(existente.getDescricao());
            if (existente instanceof DeputadoFederal) extra.setText(((DeputadoFederal) existente).getEstado());
            if (existente instanceof Presidente) extra.setText(((Presidente) existente).getPlanoGoverno());
        }
        ajustarCargo();
        atualizarPrevia();

        Botao cancelar = new Botao("Cancelar", Botao.Estilo.SECUNDARIO);
        cancelar.addActionListener(e -> dispose());
        salvar.addActionListener(e -> salvar());
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        botoes.setBackground(new Color(0xF8FAFC));
        botoes.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Tema.BORDA), BorderFactory.createEmptyBorder(14, 20, 14, 20)));
        botoes.add(cancelar);
        botoes.add(salvar);

        JPanel raiz = new JPanel(new BorderLayout());
        javax.swing.JScrollPane rolagem = new javax.swing.JScrollPane(form);
        rolagem.setBorder(null);
        rolagem.getVerticalScrollBar().setUnitIncrement(20);
        raiz.add(rolagem, BorderLayout.CENTER);
        raiz.add(botoes, BorderLayout.SOUTH);
        setContentPane(raiz);
        getRootPane().setDefaultButton(salvar);
        setSize(500, Math.min(860, java.awt.Toolkit.getDefaultToolkit().getScreenSize().height - 60));
        setLocationRelativeTo(dono);
    }

    private static JTextField campo() {
        JTextField t = new JTextField();
        t.setFont(Tema.fonte(Font.PLAIN, 14.5f));
        t.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Tema.BORDA_FORTE, 1, true), BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        t.setPreferredSize(new Dimension(200, 38));
        return t;
    }

    private static JLabel rotulo(String texto) {
        JLabel l = Ui.rotulo(texto, Tema.fonte(Font.BOLD, 12.5f), Tema.TEXTO);
        l.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
        return l;
    }

    private Cargo cargoSelecionado() { return (Cargo) cargo.getSelectedItem(); }

    private void ajustarCargo() {
        Cargo c = cargoSelecionado();
        rotuloNumero.setText("Número (" + c.getDigitos() + " dígitos)");
        rotuloExtra.setText(c == Cargo.DEPUTADO_FEDERAL ? "Estado (UF)" : "Plano de governo (resumo)");
        if (numero.getText().length() > c.getDigitos()) numero.setText(numero.getText().substring(0, c.getDigitos()));
    }

    private void salvar() {
        Candidato novo;
        try {
            String valorFoto = !fotoEnviada.isEmpty() ? fotoEnviada : foto.getText().trim();
            novo = Candidato.criar(cargoSelecionado(), nome.getText(), numero.getText(), partido.getText(),
                    valorFoto, descricao.getText(), extra.getText());
            if (fotoEnviada.isEmpty() && !foto.getText().isBlank() && !foto.getText().trim().startsWith("https://")) {
                throw new IllegalArgumentException("A foto deve ser um link que começa com https://");
            }
        } catch (IllegalArgumentException ex) {
            erro.setText(ex.getMessage());
            return;
        }
        // mantém o mesmo documento no banco quando cargo e número não mudam
        if (existente != null && existente.getCargo() == novo.getCargo() && existente.getNumero().equals(novo.getNumero())) {
            novo.setIdDocumento(existente.getIdDocumento());
        }
        salvar.setEnabled(false);
        erro.setText("Salvando…");
        erro.setForeground(Tema.SUAVE);
        new SwingWorker<Void, Void>() {
            @Override protected Void doInBackground() throws Exception {
                repositorio.salvarCandidato(novo, existente);
                return null;
            }
            @Override protected void done() {
                try {
                    get();
                    br.com.urnacidade.ui.componentes.Avatar.limparCache();
                    dispose();
                } catch (Exception ex) {
                    Throwable causa = ex.getCause() != null ? ex.getCause() : ex;
                    erro.setForeground(Tema.PERIGO);
                    erro.setText(causa.getMessage());
                    salvar.setEnabled(true);
                }
            }
        }.execute();
    }

    private JComponent criarSeletorFoto() {
        previa.setPreferredSize(new Dimension(96, 118));
        previa.setHorizontalAlignment(JLabel.CENTER);
        previa.setOpaque(true);
        previa.setBackground(new Color(0xF1F5F9));
        previa.setBorder(BorderFactory.createLineBorder(Tema.BORDA_FORTE));
        Botao escolher = new Botao("Escolher imagem…", Botao.Estilo.SECUNDARIO).margem(9, 14);
        Botao remover = new Botao("Remover", Botao.Estilo.FANTASMA).margem(9, 14);
        escolher.addActionListener(e -> escolherImagem());
        remover.addActionListener(e -> { fotoEnviada = ""; foto.setText(""); atualizarPrevia(); });
        JPanel botoes = new JPanel();
        botoes.setOpaque(false);
        botoes.setLayout(new javax.swing.BoxLayout(botoes, javax.swing.BoxLayout.Y_AXIS));
        for (JComponent c : new JComponent[]{escolher, remover, infoFoto}) {
            c.setAlignmentX(Component.LEFT_ALIGNMENT);
            botoes.add(c);
            botoes.add(javax.swing.Box.createVerticalStrut(6));
        }
        JPanel p = new JPanel(new BorderLayout(14, 0));
        p.setOpaque(false);
        p.add(previa, BorderLayout.WEST);
        p.add(botoes, BorderLayout.CENTER);
        return p;
    }

    /** Abre a imagem do computador, reduz o tamanho e guarda como texto base64 no Firestore. */
    private void escolherImagem() {
        javax.swing.JFileChooser escolha = new javax.swing.JFileChooser();
        escolha.setDialogTitle("Escolha a foto do candidato");
        escolha.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Imagens (JPG, PNG)", "jpg", "jpeg", "png", "bmp", "gif"));
        if (escolha.showOpenDialog(this) != javax.swing.JFileChooser.APPROVE_OPTION) return;
        try {
            java.awt.image.BufferedImage original = javax.imageio.ImageIO.read(escolha.getSelectedFile());
            if (original == null) throw new IllegalArgumentException("Formato de imagem não suportado. Use JPG ou PNG.");
            fotoEnviada = FotoUtil.paraBase64(original);
            foto.setText("");
            erro.setText(" ");
            atualizarPrevia();
        } catch (Exception ex) {
            erro.setForeground(Tema.PERIGO);
            erro.setText("Não foi possível abrir a imagem: " + ex.getMessage());
        }
    }

    private void atualizarPrevia() {
        java.awt.image.BufferedImage img = null;
        if (!fotoEnviada.isEmpty()) img = FotoUtil.deBase64(fotoEnviada);
        if (img != null) {
            previa.setIcon(new javax.swing.ImageIcon(FotoUtil.recortar(img, 96, 118)));
            previa.setText(null);
            infoFoto.setText("Imagem salva no banco (" + (fotoEnviada.length() * 3 / 4 / 1024) + " KB)");
        } else {
            previa.setIcon(null);
            previa.setText(foto.getText().isBlank() ? "sem foto" : "link");
            previa.setFont(Tema.fonte(Font.PLAIN, 12));
            previa.setForeground(Tema.SUAVE);
            infoFoto.setText("JPG ou PNG. A imagem é reduzida automaticamente.");
        }
    }

    /** Deixa digitar apenas números no campo "Número", respeitando o limite do cargo. */
    private class SomenteDigitos extends DocumentFilter {
        @Override
        public void insertString(FilterBypass fb, int off, String s, AttributeSet a) throws BadLocationException {
            replace(fb, off, 0, s, a);
        }

        @Override
        public void replace(FilterBypass fb, int off, int len, String s, AttributeSet a) throws BadLocationException {
            if (s == null) return;
            String digitos = s.replaceAll("\\D", "");
            int max = cargoSelecionado().getDigitos();
            int livre = max - (fb.getDocument().getLength() - len);
            if (livre <= 0) return;
            if (digitos.length() > livre) digitos = digitos.substring(0, livre);
            super.replace(fb, off, len, digitos, a);
        }
    }
}
