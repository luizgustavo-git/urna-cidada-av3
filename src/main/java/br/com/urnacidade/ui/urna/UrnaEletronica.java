package br.com.urnacidade.ui.urna;

import br.com.urnacidade.dados.RepositorioUrna;
import br.com.urnacidade.modelo.Candidato;
import br.com.urnacidade.modelo.Cargo;
import br.com.urnacidade.modelo.Votacao;
import br.com.urnacidade.modelo.Voto;
import br.com.urnacidade.ui.Sons;
import br.com.urnacidade.ui.componentes.Botao;
import br.com.urnacidade.ui.componentes.Etiqueta;
import br.com.urnacidade.ui.componentes.Icone;
import br.com.urnacidade.ui.componentes.Tema;
import br.com.urnacidade.ui.componentes.Ui;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.InputMap;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import javax.swing.Timer;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;

/**
 * A urna eletrônica: corpo, visor e teclado, mais a máquina de estados da
 * votação (aguardando → votando → gravando → fim).
 */
public class UrnaEletronica extends JPanel {

    private enum Fase { ESPERA, VOTANDO, GRAVANDO, ERRO, FIM }

    private static final String ESPERA = "espera", VOTO = "voto", GRAVANDO = "gravando", ERRO = "erro", FIM = "fim";

    private final RepositorioUrna repositorio;
    private final CardLayout cartoes = new CardLayout();
    private final JPanel visor = Ui.transparente(cartoes);
    private final TelaVoto telaVoto = new TelaVoto();

    private final JLabel mensagemErro = Ui.rotulo(" ", Tema.fonte(Font.PLAIN, 14), Tema.SUAVE);
    private final JLabel detalheFim = Ui.rotulo(" ", Tema.mono(Font.PLAIN, 12.5f), Tema.SUAVE);
    private final JLabel contagemFim = Ui.rotulo(" ", Tema.fonte(Font.PLAIN, 13.5f), Tema.SUAVE);
    private final JLabel textoGravando = Ui.rotulo("GRAVANDO", Tema.titulo(34), Tema.PRIMARIA);
    private final Timer animacaoGravando;
    private Timer contagem;

    private Fase fase = Fase.ESPERA;
    private Votacao sessao;
    private String digitos = "";
    private boolean branco;
    private Candidato candidato;

    public UrnaEletronica(RepositorioUrna repositorio) {
        super(new BorderLayout(0, 14));
        this.repositorio = repositorio;
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(18, 20, 16, 20));

        add(criarFaixaSuperior(), BorderLayout.NORTH);

        JPanel centro = Ui.transparente(new BorderLayout(18, 0));
        centro.add(criarMolduraVisor(), BorderLayout.CENTER);
        centro.add(criarTeclado(), BorderLayout.EAST);
        add(centro, BorderLayout.CENTER);

        JLabel legenda = Ui.rotulo("Teclado do computador também funciona:  0–9 números  ·  Enter CONFIRMA  ·  Backspace CORRIGE  ·  B BRANCO",
                Tema.fonte(Font.PLAIN, 12), new Color(0x9FB0C8));
        legenda.setHorizontalAlignment(SwingConstants.CENTER);
        add(legenda, BorderLayout.SOUTH);

        animacaoGravando = new Timer(380, new java.awt.event.ActionListener() {
            int pontos;
            @Override public void actionPerformed(ActionEvent e) {
                pontos = (pontos + 1) % 4;
                textoGravando.setText("GRAVANDO" + ".".repeat(pontos) + " ".repeat(3 - pontos));
            }
        });

        registrarAtalhos();
        mostrarEspera();
    }

    // ------------------------------------------------------------------ montagem visual

    private JComponent criarFaixaSuperior() {
        JPanel faixa = Ui.transparente(new BorderLayout());
        JLabel marca = Ui.rotulo("URNA CIDADÃ", Tema.sobrelinha(12.5f), new Color(0xE2E8F0));
        marca.setIcon(new Icone(Icone.Tipo.ESCUDO, 18, new Color(0x93C5FD)));
        marca.setIconTextGap(9);
        faixa.add(marca, BorderLayout.WEST);

        JButton som = new JButton();
        som.setContentAreaFilled(false);
        som.setBorderPainted(false);
        som.setFocusable(false);
        som.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        som.setToolTipText("Ligar/desligar som");
        Runnable atualizarSom = () -> som.setIcon(new Icone(Sons.isLigado() ? Icone.Tipo.SOM : Icone.Tipo.MUDO, 18, new Color(0xCBD5E1)));
        atualizarSom.run();
        som.addActionListener(e -> { Sons.setLigado(!Sons.isLigado()); atualizarSom.run(); });

        Etiqueta eleicoes = new Etiqueta("ELEIÇÕES 2026", new Color(0xCBD5E1), new Color(255, 255, 255, 18))
                .borda(new Color(255, 255, 255, 40));
        faixa.add(Ui.linha(6, som, eleicoes), BorderLayout.EAST);
        return faixa;
    }

    private JComponent criarMolduraVisor() {
        visor.add(criarTelaEspera(), ESPERA);
        visor.add(telaVoto, VOTO);
        visor.add(criarTelaGravando(), GRAVANDO);
        visor.add(criarTelaErro(), ERRO);
        visor.add(criarTelaFim(), FIM);

        JPanel tela = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                Tema.suavizar(g2);
                g2.setPaint(new GradientPaint(0, 0, Color.WHITE, 0, getHeight(), Tema.TELA));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.dispose();
            }
        };
        tela.setOpaque(false);
        tela.setBorder(BorderFactory.createEmptyBorder(22, 26, 20, 26));
        tela.add(visor);
        tela.setPreferredSize(new Dimension(560, 420));

        // moldura escura ao redor do visor (o "vidro" da urna)
        JPanel moldura = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                Tema.suavizar(g2);
                g2.setColor(new Color(0x0A1220));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                g2.setColor(new Color(255, 255, 255, 22));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 20, 20);
                g2.dispose();
            }
        };
        moldura.setOpaque(false);
        moldura.setBorder(BorderFactory.createEmptyBorder(9, 9, 9, 9));
        moldura.add(tela);
        return moldura;
    }

    private JComponent centralizado(Component... itens) {
        JPanel coluna = new JPanel();
        coluna.setOpaque(false);
        coluna.setLayout(new BoxLayout(coluna, BoxLayout.Y_AXIS));
        for (Component c : itens) {
            if (c instanceof JComponent) ((JComponent) c).setAlignmentX(Component.CENTER_ALIGNMENT);
            coluna.add(c);
        }
        JPanel p = Ui.transparente(new GridBagLayout());
        p.add(coluna);
        return p;
    }

    private JComponent criarTelaEspera() {
        Botao liberar = new Botao("LIBERAR URNA", Botao.Estilo.PRIMARIO).margem(14, 30).tamanhoFonte(15);
        liberar.addActionListener(e -> liberar());
        JLabel titulo = Ui.rotulo("AGUARDE", Tema.titulo(48), Tema.PRIMARIA);
        return centralizado(
                Ui.selo(Icone.Tipo.URNA, Tema.PRIMARIA, Tema.PRIMARIA_CLARA, 64),
                Box.createVerticalStrut(18),
                titulo,
                Box.createVerticalStrut(6),
                Ui.rotulo("O mesário deve liberar a urna para o próximo eleitor.", Tema.fonte(Font.PLAIN, 15.5f), Tema.SUAVE),
                Box.createVerticalStrut(26),
                liberar,
                Box.createVerticalStrut(10),
                Ui.rotulo("ou pressione Enter", Tema.fonte(Font.PLAIN, 12.5f), Tema.BORDA_FORTE));
    }

    private JComponent criarTelaGravando() {
        textoGravando.setFont(Tema.mono(Font.BOLD, 30));
        return centralizado(
                Ui.selo(Icone.Tipo.BANCO, Tema.PRIMARIA, Tema.PRIMARIA_CLARA, 58),
                Box.createVerticalStrut(18),
                textoGravando,
                Box.createVerticalStrut(8),
                Ui.rotulo("Enviando os votos para o banco de dados. Não desligue a urna.", Tema.fonte(Font.PLAIN, 14.5f), Tema.SUAVE));
    }

    private JComponent criarTelaErro() {
        Botao tentar = new Botao("TENTAR NOVAMENTE", Botao.Estilo.PRIMARIO).margem(13, 26);
        tentar.addActionListener(e -> gravar());
        return centralizado(
                Ui.selo(Icone.Tipo.ALERTA, Tema.PERIGO, Tema.PERIGO_CLARO, 58),
                Box.createVerticalStrut(16),
                Ui.rotulo("NÃO FOI POSSÍVEL GRAVAR", Tema.titulo(26), Tema.PERIGO),
                Box.createVerticalStrut(8),
                mensagemErro,
                Box.createVerticalStrut(4),
                Ui.rotulo("Os votos continuam guardados nesta urna. Verifique a internet e tente de novo.", Tema.fonte(Font.PLAIN, 13.5f), Tema.SUAVE),
                Box.createVerticalStrut(20),
                tentar);
    }

    private JComponent criarTelaFim() {
        Botao proximo = new Botao("PRÓXIMO ELEITOR", Botao.Estilo.SECUNDARIO).margem(12, 24);
        proximo.addActionListener(e -> mostrarEspera());
        JLabel fim = Ui.rotulo("FIM", Tema.titulo(120), Tema.PRIMARIA);
        return centralizado(
                fim,
                Ui.rotulo("VOTO REGISTRADO", Tema.sobrelinha(13), Tema.SUCESSO),
                Box.createVerticalStrut(10),
                Ui.rotulo("Obrigado por participar da simulação!", Tema.fonte(Font.PLAIN, 15.5f), Tema.TEXTO),
                Box.createVerticalStrut(6),
                detalheFim,
                Box.createVerticalStrut(20),
                proximo,
                Box.createVerticalStrut(10),
                contagemFim);
    }

    private JComponent criarTeclado() {
        JPanel numeros = Ui.transparente(new GridLayout(4, 3, 10, 10));
        for (String n : new String[]{"1", "2", "3", "4", "5", "6", "7", "8", "9", "", "0", ""}) {
            if (n.isEmpty()) { numeros.add(Box.createGlue()); continue; }
            TeclaUrna t = new TeclaUrna(n, Tema.TECLA, Color.WHITE, 24);
            t.addActionListener(e -> digitar(n.charAt(0)));
            numeros.add(t);
        }

        TeclaUrna branco = new TeclaUrna("BRANCO", Tema.TECLA_BRANCO, Tema.TINTA, 12.5f);
        TeclaUrna corrige = new TeclaUrna("CORRIGE", Tema.TECLA_CORRIGE, Color.WHITE, 12.5f);
        TeclaUrna confirma = new TeclaUrna("CONFIRMA", Tema.TECLA_CONFIRMA, Color.WHITE, 12.5f);
        branco.addActionListener(e -> votarBranco());
        corrige.addActionListener(e -> corrigir());
        confirma.addActionListener(e -> confirmar());
        JPanel acoes = Ui.transparente(new GridLayout(1, 3, 8, 0));
        acoes.add(branco);
        acoes.add(corrige);
        acoes.add(confirma);
        acoes.setPreferredSize(new Dimension(10, 64));

        JPanel teclado = new JPanel(new BorderLayout(0, 16)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                Tema.suavizar(g2);
                g2.setColor(new Color(0x0F1828));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
                g2.setColor(new Color(255, 255, 255, 16));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
                g2.dispose();
            }
        };
        teclado.setOpaque(false);
        teclado.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        teclado.add(numeros, BorderLayout.CENTER);
        teclado.add(acoes, BorderLayout.SOUTH);
        teclado.setPreferredSize(new Dimension(300, 10));
        return teclado;
    }

    @Override
    protected void paintComponent(Graphics g) {
        // corpo da urna: cinza-azulado escuro com leve degradê e borda clara
        Graphics2D g2 = (Graphics2D) g.create();
        Tema.suavizar(g2);
        int w = getWidth(), h = getHeight();
        g2.setColor(new Color(15, 23, 42, 30));
        g2.fillRoundRect(2, 8, w - 4, h - 8, 30, 30);
        g2.setPaint(new GradientPaint(0, 0, Tema.URNA_CORPO, 0, h, Tema.URNA_CORPO_ESCURO));
        g2.fillRoundRect(0, 0, w, h - 6, 28, 28);
        g2.setColor(new Color(255, 255, 255, 30));
        g2.drawRoundRect(0, 0, w - 1, h - 7, 28, 28);
        g2.dispose();
    }

    // ------------------------------------------------------------------ teclado físico

    private void registrarAtalhos() {
        InputMap mapa = getInputMap(WHEN_IN_FOCUSED_WINDOW);
        for (int i = 0; i <= 9; i++) {
            char d = (char) ('0' + i);
            String id = "digito" + i;
            mapa.put(KeyStroke.getKeyStroke(KeyEvent.VK_0 + i, 0), id);
            mapa.put(KeyStroke.getKeyStroke(KeyEvent.VK_NUMPAD0 + i, 0), id);
            getActionMap().put(id, acao(() -> digitar(d)));
        }
        mapa.put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "confirma");
        mapa.put(KeyStroke.getKeyStroke(KeyEvent.VK_BACK_SPACE, 0), "corrige");
        mapa.put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "corrige");
        mapa.put(KeyStroke.getKeyStroke(KeyEvent.VK_B, 0), "branco");
        getActionMap().put("confirma", acao(this::confirmar));
        getActionMap().put("corrige", acao(this::corrigir));
        getActionMap().put("branco", acao(this::votarBranco));
    }

    private AbstractAction acao(Runnable r) {
        return new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) {
                if (isShowing()) r.run();   // só reage quando a aba Urna está visível
            }
        };
    }

    // ------------------------------------------------------------------ regras da votação

    private void mostrarEspera() {
        if (contagem != null) contagem.stop();
        fase = Fase.ESPERA;
        sessao = null;
        cartoes.show(visor, ESPERA);
    }

    private void liberar() {
        if (fase != Fase.ESPERA) return;
        sessao = new Votacao();
        sessao.iniciarVotacao();
        fase = Fase.VOTANDO;
        Sons.tecla();
        novoCargo(null);
        cartoes.show(visor, VOTO);
    }

    private void novoCargo(String dica) {
        digitos = "";
        branco = false;
        candidato = null;
        atualizarTela(dica);
    }

    private void atualizarTela(String dica) {
        Cargo cargo = sessao.getCargoAtual();
        telaVoto.mostrar(cargo, cargo.getOrdem(), Cargo.values().length, digitos, branco, candidato, dica);
    }

    private void digitar(char d) {
        if (fase != Fase.VOTANDO) return;
        Cargo cargo = sessao.getCargoAtual();
        if (branco) {
            Sons.erro();
            atualizarTela("Voto em branco selecionado. Aperte CORRIGE para digitar um número.");
            return;
        }
        if (digitos.length() >= cargo.getDigitos()) return;
        digitos += d;
        if (digitos.length() == cargo.getDigitos()) {
            candidato = repositorio.buscarCandidato(digitos, cargo);
            if (candidato != null) Sons.candidato(); else Sons.erro();
        } else {
            Sons.tecla();
        }
        atualizarTela(null);
    }

    private void votarBranco() {
        if (fase != Fase.VOTANDO) return;
        if (!digitos.isEmpty()) {
            Sons.erro();
            atualizarTela("Para votar em BRANCO, aperte CORRIGE primeiro e depois BRANCO.");
            return;
        }
        branco = true;
        Sons.tecla();
        atualizarTela(null);
    }

    private void corrigir() {
        if (fase != Fase.VOTANDO) return;
        Sons.tecla();
        novoCargo(null);
    }

    private void confirmar() {
        switch (fase) {
            case ESPERA: liberar(); return;
            case FIM: mostrarEspera(); return;
            case ERRO: gravar(); return;
            case GRAVANDO: return;
            default:
        }
        Cargo cargo = sessao.getCargoAtual();
        if (!branco && digitos.length() < cargo.getDigitos()) {
            Sons.erro();
            atualizarTela("Digite os " + cargo.getDigitos() + " números do candidato ou aperte BRANCO.");
            return;
        }
        Voto voto;
        if (branco) voto = Voto.branco(cargo, sessao.getId());
        else if (candidato != null) voto = Voto.valido(cargo, digitos, sessao.getId());
        else voto = Voto.nulo(cargo, digitos, sessao.getId());
        sessao.registrarVoto(voto);

        if (!sessao.isCompleta()) {
            Sons.confirma();
            novoCargo(null);
        } else {
            sessao.finalizarVotacao();
            gravar();
        }
    }

    private void gravar() {
        fase = Fase.GRAVANDO;
        cartoes.show(visor, GRAVANDO);
        animacaoGravando.start();
        final Votacao gravando = sessao;
        new SwingWorker<Long, Void>() {
            @Override protected Long doInBackground() throws Exception {
                long inicio = System.nanoTime();
                repositorio.salvarVotacao(gravando);
                return (System.nanoTime() - inicio) / 1_000_000;
            }
            @Override protected void done() {
                animacaoGravando.stop();
                try {
                    long ms = get();
                    mostrarFim(gravando, ms);
                } catch (Exception ex) {
                    Throwable causa = ex.getCause() != null ? ex.getCause() : ex;
                    String msg = causa.getMessage() == null ? causa.getClass().getSimpleName() : causa.getMessage();
                    mensagemErro.setText(msg.length() > 90 ? msg.substring(0, 90) + "…" : msg);
                    fase = Fase.ERRO;
                    Sons.erro();
                    cartoes.show(visor, ERRO);
                }
            }
        }.execute();
    }

    private void mostrarFim(Votacao gravada, long ms) {
        fase = Fase.FIM;
        Sons.fim();
        String origem = repositorio.getEstado() == RepositorioUrna.Estado.DEMONSTRACAO ? "memória local" : "Firestore";
        detalheFim.setText("sessão " + gravada.getId().substring(0, 8) + " · " + origem + " · " + ms + " ms");
        cartoes.show(visor, FIM);

        final int[] segundos = {8};
        contagemFim.setText("Voltando para AGUARDE em " + segundos[0] + " s");
        if (contagem != null) contagem.stop();
        contagem = new Timer(1000, e -> {
            segundos[0]--;
            if (segundos[0] <= 0 || fase != Fase.FIM) {
                ((Timer) e.getSource()).stop();
                if (fase == Fase.FIM) mostrarEspera();
            } else {
                contagemFim.setText("Voltando para AGUARDE em " + segundos[0] + " s");
            }
        });
        contagem.start();
    }
}
