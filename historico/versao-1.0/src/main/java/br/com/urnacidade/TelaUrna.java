package br.com.urnacidade;

import javax.swing.*;
import java.awt.*;

public class TelaUrna extends JFrame {

    private Votacao votacao;
    private boolean votoBranco = false;
    private boolean consultando = false;
    private boolean salvando = false;

    private Candidato candidatoAtual;

    private JTextField campoNumero;
    private JLabel lblCargo;
    private JLabel lblMensagem;
    private JLabel lblNome;
    private JLabel lblPartido;

    private JButton botaoBranco;
    private JButton botaoCorrige;
    private JButton botaoConfirma;

    private String cargoAtual = "DEPUTADO FEDERAL";
    private String numeroDigitado = "";

    private int versaoConsulta = 0;

    public TelaUrna() {
        votacao = new Votacao();
        votacao.iniciarVotacao();
        setTitle("Urna Cidadã - Simulação Educativa");
        setSize(950, 570);

        // Fecha somente a urna, mantendo o menu principal.
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        setLocationRelativeTo(null);
        setLayout(new BorderLayout(12, 12));
        getContentPane().setBackground(new Color(225, 232, 238));

        criarVisor();
        criarTeclado();

        setVisible(true);
    }

    private void criarVisor() {

        JPanel painel = new JPanel(new BorderLayout(10, 15));
        painel.setBackground(Color.WHITE);
        painel.setBorder(
            BorderFactory.createEmptyBorder(25, 25, 25, 25)
        );

        JPanel cabecalho = new JPanel(new GridLayout(3, 1, 5, 5));
        cabecalho.setBackground(Color.WHITE);

        JLabel titulo = new JLabel(
            "URNA CIDADÃ - SIMULAÇÃO EDUCATIVA",
            SwingConstants.CENTER
        );
        titulo.setFont(new Font("Arial", Font.BOLD, 16));
        titulo.setForeground(new Color(36, 108, 155));

        JLabel seuVoto = new JLabel(
            "SEU VOTO PARA", SwingConstants.CENTER
        );
        seuVoto.setFont(new Font("Arial", Font.BOLD, 19));

        lblCargo = new JLabel(
            cargoAtual, SwingConstants.CENTER
        );
        lblCargo.setFont(new Font("Arial", Font.BOLD, 28));
        lblCargo.setForeground(new Color(24, 57, 87));

        cabecalho.add(titulo);
        cabecalho.add(seuVoto);
        cabecalho.add(lblCargo);

        campoNumero = new JTextField();
        campoNumero.setFont(new Font("Arial", Font.BOLD, 42));
        campoNumero.setHorizontalAlignment(JTextField.CENTER);
        campoNumero.setEditable(false);
        campoNumero.setFocusable(false);
        campoNumero.setBackground(new Color(241, 245, 249));
        campoNumero.setForeground(new Color(24, 57, 87));
        campoNumero.setPreferredSize(new Dimension(300, 85));

        JPanel informacoes = new JPanel(new GridLayout(3, 1, 5, 5));
        informacoes.setBackground(Color.WHITE);

        lblNome = new JLabel(
            "Nome: --", SwingConstants.CENTER
        );
        lblNome.setFont(new Font("Arial", Font.BOLD, 19));

        lblPartido = new JLabel(
            "Partido: --", SwingConstants.CENTER
        );
        lblPartido.setFont(new Font("Arial", Font.PLAIN, 18));

        lblMensagem = new JLabel(
            "Digite o número do candidato",
            SwingConstants.CENTER
        );
        lblMensagem.setFont(new Font("Arial", Font.BOLD, 16));
        lblMensagem.setForeground(new Color(36, 108, 155));

        informacoes.add(lblNome);
        informacoes.add(lblPartido);
        informacoes.add(lblMensagem);

        painel.add(cabecalho, BorderLayout.NORTH);
        painel.add(campoNumero, BorderLayout.CENTER);
        painel.add(informacoes, BorderLayout.SOUTH);

        add(painel, BorderLayout.CENTER);
    }

    private void criarTeclado() {

        JPanel painelTeclado = new JPanel(new BorderLayout(10, 15));
        painelTeclado.setBackground(new Color(48, 52, 56));
        painelTeclado.setBorder(
            BorderFactory.createEmptyBorder(20, 15, 20, 15)
        );
        painelTeclado.setPreferredSize(new Dimension(355, 0));

        JPanel numeros = new JPanel(new GridLayout(4, 3, 8, 8));
        numeros.setBackground(new Color(48, 52, 56));

        String[] teclas = {
            "1", "2", "3",
            "4", "5", "6",
            "7", "8", "9",
            "", "0", ""
        };

        for (String tecla : teclas) {

            JButton botao = new JButton(tecla);
            botao.setFont(new Font("Arial", Font.BOLD, 25));
            botao.setFocusable(false);

            if (!tecla.isEmpty()) {
                botao.setBackground(new Color(224, 233, 241));
                botao.addActionListener(e -> digitarNumero(tecla));
            } else {
                botao.setEnabled(false);
                botao.setVisible(false);
            }

            numeros.add(botao);
        }

        JPanel acoes = new JPanel(new GridLayout(1, 3, 6, 6));
        acoes.setBackground(new Color(48, 52, 56));

        botaoBranco = new JButton("BRANCO");
        botaoCorrige = new JButton("CORRIGE");
        botaoConfirma = new JButton("CONFIRMA");

        configurarAcao(botaoBranco, Color.WHITE);
        configurarAcao(botaoCorrige, new Color(255, 193, 7));
        configurarAcao(botaoConfirma, new Color(55, 205, 85));

        botaoBranco.addActionListener(e -> votarBranco());
        botaoCorrige.addActionListener(e -> corrigir());
        botaoConfirma.addActionListener(e -> confirmar());

        acoes.add(botaoBranco);
        acoes.add(botaoCorrige);
        acoes.add(botaoConfirma);

        painelTeclado.add(numeros, BorderLayout.CENTER);
        painelTeclado.add(acoes, BorderLayout.SOUTH);

        add(painelTeclado, BorderLayout.EAST);
    }

    private void configurarAcao(JButton botao, Color cor) {
        botao.setBackground(cor);
        botao.setForeground(Color.BLACK);
        botao.setFont(new Font("Arial", Font.BOLD, 12));
        botao.setFocusable(false);
        botao.setPreferredSize(new Dimension(100, 48));
    }

    private void digitarNumero(String numero) {

        if (salvando || consultando) {
            return;
        }

        if (votoBranco) {
            votoBranco = false;
            lblMensagem.setText("Digite o número do candidato");
        }

        int limite = cargoAtual.equals("DEPUTADO FEDERAL") ? 4 : 2;

        if (numeroDigitado.length() >= limite) {
            return;
        }

        numeroDigitado += numero;
        candidatoAtual = null;

        campoNumero.setText(numeroDigitado);
        lblNome.setText("Nome: --");
        lblPartido.setText("Partido: --");

        if (numeroDigitado.length() < limite) {
            lblMensagem.setText("Continue digitando o número");
            return;
        }

        consultarCandidato();
    }

    private void consultarCandidato() {

        consultando = true;
        atualizarBotoes();

        lblMensagem.setText("Consultando candidato...");

        final String numeroConsultado = numeroDigitado;
        final String cargoConsultado = cargoAtual;
        final int consultaAtual = ++versaoConsulta;

        SwingWorker<Candidato, Void> consulta = new SwingWorker<>() {

            @Override
            protected Candidato doInBackground() throws Exception {
                return FirebaseService.buscarCandidato(
                    numeroConsultado,
                    cargoConsultado.replace(" ", "_")
                );
            }

            @Override
            protected void done() {

                // Ignora resultados de consultas antigas.
                if (consultaAtual != versaoConsulta) {
                    return;
                }

                consultando = false;
                atualizarBotoes();

                try {
                    candidatoAtual = get();

                    if (candidatoAtual != null) {
                        lblNome.setText(
                            "Nome: " + candidatoAtual.getNome()
                        );
                        lblPartido.setText(
                            "Partido: " + candidatoAtual.getPartido()
                        );
                        lblMensagem.setText(
                            "Candidato encontrado. Confirme seu voto."
                        );
                    } else {
                        lblNome.setText("Nome: não encontrado");
                        lblPartido.setText("Partido: --");
                        lblMensagem.setText(
                            "NÚMERO NÃO ENCONTRADO - VOTO NULO"
                        );
                    }

                } catch (Exception erro) {
                    candidatoAtual = null;
                    lblMensagem.setText(
                        "Erro na consulta. Corrija e tente novamente."
                    );

                    // Não permite confirmar como nulo após erro.
                    botaoConfirma.setEnabled(false);
                    erro.printStackTrace();
                }
            }
        };

        consulta.execute();
    }

    private void votarBranco() {

        if (salvando) {
            return;
        }

        versaoConsulta++;
        consultando = false;

        votoBranco = true;
        numeroDigitado = "";
        candidatoAtual = null;

        campoNumero.setText("");
        lblNome.setText("Nome: --");
        lblPartido.setText("Partido: --");
        lblMensagem.setText("VOTO EM BRANCO");

        atualizarBotoes();
    }

    private void corrigir() {

        if (salvando) {
            return;
        }

        versaoConsulta++;
        consultando = false;

        votoBranco = false;
        numeroDigitado = "";
        candidatoAtual = null;

        campoNumero.setText("");
        lblNome.setText("Nome: --");
        lblPartido.setText("Partido: --");
        lblMensagem.setText("Digite o número do candidato");

        atualizarBotoes();
    }

    private void atualizarBotoes() {

        botaoBranco.setEnabled(!salvando);
        botaoCorrige.setEnabled(!salvando);
        botaoConfirma.setEnabled(!salvando && !consultando);
    }

    private void confirmar() {

        if (salvando || consultando || !botaoConfirma.isEnabled()) {
            return;
        }

        int limite = cargoAtual.equals("DEPUTADO FEDERAL") ? 4 : 2;

        TipoVoto tipo;
        String numeroVoto;

        if (votoBranco) {
            tipo = TipoVoto.BRANCO;
            numeroVoto = "";

        } else if (numeroDigitado.length() != limite) {
            JOptionPane.showMessageDialog(
                this,
                "Digite todos os números ou escolha BRANCO."
            );
            return;

        } else if (candidatoAtual != null
                && numeroDigitado.equals(candidatoAtual.getNumero())) {

            tipo = TipoVoto.VALIDO;
            numeroVoto = numeroDigitado;

        } else {
            tipo = TipoVoto.NULO;
            numeroVoto = numeroDigitado;
        }

        String cargoFirebase = cargoAtual.replace(" ", "_");

        Voto voto = new Voto(cargoFirebase, numeroVoto, tipo);

        salvando = true;
        atualizarBotoes();

        SwingWorker<Void, Void> trabalhador = new SwingWorker<>() {

            @Override
            protected Void doInBackground() throws Exception {
                FirebaseService.salvarVoto(voto);
                return null;
            }

            @Override
            protected void done() {

                try {
                    get();

                    votacao.registrarVoto(voto);
                    JOptionPane.showMessageDialog(
                        TelaUrna.this,
                        "Voto registrado com sucesso!"
                    );

                    votoBranco = false;
                    numeroDigitado = "";
                    candidatoAtual = null;

                    campoNumero.setText("");
                    lblNome.setText("Nome: --");
                    lblPartido.setText("Partido: --");

                    if (cargoAtual.equals("DEPUTADO FEDERAL")) {
                        cargoAtual = "PRESIDENTE";
                        lblCargo.setText(cargoAtual);
                        lblMensagem.setText(
                            "Digite o número do candidato"
                        );

                    } else {

                        votacao.finalizarVotacao();

                        new SwingWorker<Void, Void>() {

                            @Override
                            protected Void doInBackground() throws Exception {
                                FirebaseService.salvarVotacao(votacao);
                                return null;
                            }

                            @Override
                            protected void done() {
                                try {
                                    get();
                                    System.out.println("Sessão registrada no Firebase!");
                                } catch (Exception erro) {
                                    System.err.println(
                                        "Não foi possível salvar a sessão de votação."
                                    );
                                    erro.printStackTrace();
                                }
                            }

                        }.execute();

                        JOptionPane.showMessageDialog(
                            TelaUrna.this,
                            "FIM DA VOTAÇÃO!\nObrigado por participar."
                        );

                         System.out.println(
                            "Status da votação: " + votacao.getStatus()
                        );

                        dispose();
                    }

                } catch (Exception erro) {

                    JOptionPane.showMessageDialog(
                        TelaUrna.this,
                        "Erro ao salvar voto no Firebase.\n"
                        + "Tente novamente."
                    );

                    erro.printStackTrace();

                } finally {
                    salvando = false;
                    atualizarBotoes();
                }
            }
        };

        trabalhador.execute();
    }
}
