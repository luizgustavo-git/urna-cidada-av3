package br.com.urnacidade;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.Map;
import java.util.TreeMap;

import com.google.cloud.firestore.QueryDocumentSnapshot;
import com.google.cloud.firestore.QuerySnapshot;

public class TelaResultado extends JFrame {

    private JLabel lblCargo;
    private JLabel lblValidos;
    private JLabel lblBrancos;
    private JLabel lblNulos;
    private JLabel lblTotal;
    private JLabel lblMensagem;

    private JTable tabelaCandidatos;
    private DefaultTableModel modeloTabela;

    private JButton btnDeputado;
    private JButton btnPresidente;

    private Color azulEscuro = new Color(24, 57, 87);
    private Color azul = new Color(36, 108, 155);
    private Color verde = new Color(47, 121, 90);

    public TelaResultado() {
        setTitle("Urna Cidadã - Resultados da Votação");
        setSize(750, 650);
        setMinimumSize(new Dimension(650, 550));
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        criarInterface();

        setVisible(true);
    }

    private void criarInterface() {

        JPanel principal = new JPanel(new BorderLayout(15, 15));
        principal.setBackground(new Color(240, 244, 248));
        principal.setBorder(
            BorderFactory.createEmptyBorder(0, 20, 15, 20)
        );

        // Cabeçalho
        JPanel cabecalho = new JPanel(new GridLayout(2, 1, 5, 5));
        cabecalho.setBackground(azulEscuro);
        cabecalho.setBorder(
            BorderFactory.createEmptyBorder(20, 10, 20, 10)
        );

        JLabel titulo = new JLabel(
            "RESULTADOS DA VOTAÇÃO",
            SwingConstants.CENTER
        );
        titulo.setFont(new Font("Arial", Font.BOLD, 27));
        titulo.setForeground(Color.WHITE);

        JLabel subtitulo = new JLabel(
            "URNA CIDADÃ - SIMULAÇÃO EDUCATIVA",
            SwingConstants.CENTER
        );
        subtitulo.setFont(new Font("Arial", Font.PLAIN, 14));
        subtitulo.setForeground(Color.WHITE);

        cabecalho.add(titulo);
        cabecalho.add(subtitulo);

        // Botões de seleção dos cargos
        JPanel painelBotoes = new JPanel(new GridLayout(1, 2, 12, 0));
        painelBotoes.setOpaque(false);

        btnDeputado = new JButton("DEPUTADO FEDERAL");
        btnPresidente = new JButton("PRESIDENTE");

        configurarBotao(btnDeputado, azul);
        configurarBotao(btnPresidente, verde);

        btnDeputado.addActionListener(
            e -> mostrarResultados("DEPUTADO_FEDERAL")
        );

        btnPresidente.addActionListener(
            e -> mostrarResultados("PRESIDENTE")
        );

        painelBotoes.add(btnDeputado);
        painelBotoes.add(btnPresidente);

        JPanel parteSuperior = new JPanel(new BorderLayout(0, 15));
        parteSuperior.setOpaque(false);
        parteSuperior.add(cabecalho, BorderLayout.NORTH);
        parteSuperior.add(painelBotoes, BorderLayout.SOUTH);

        // Título do cargo selecionado
        lblCargo = new JLabel(
            "Selecione um cargo para visualizar os resultados",
            SwingConstants.CENTER
        );
        lblCargo.setFont(new Font("Arial", Font.BOLD, 19));
        lblCargo.setForeground(azulEscuro);

        // Tabela de candidatos
        modeloTabela = new DefaultTableModel(
            new Object[]{"NÚMERO DO CANDIDATO", "VOTOS"}, 0
        ) {
            @Override
            public boolean isCellEditable(int linha, int coluna) {
                return false;
            }
        };

        tabelaCandidatos = new JTable(modeloTabela);
        tabelaCandidatos.setFont(new Font("Arial", Font.PLAIN, 16));
        tabelaCandidatos.setRowHeight(32);
        tabelaCandidatos.getTableHeader().setFont(
            new Font("Arial", Font.BOLD, 14)
        );
        tabelaCandidatos.setFillsViewportHeight(true);

        JScrollPane rolagem = new JScrollPane(tabelaCandidatos);
        rolagem.setBorder(
            BorderFactory.createTitledBorder("VOTOS POR CANDIDATO")
        );

        // Cartões com os totais
        lblValidos = new JLabel("0", SwingConstants.CENTER);
        lblBrancos = new JLabel("0", SwingConstants.CENTER);
        lblNulos = new JLabel("0", SwingConstants.CENTER);
        lblTotal = new JLabel("0", SwingConstants.CENTER);

        JPanel painelContadores = new JPanel(new GridLayout(1, 3, 12, 0));
        painelContadores.setOpaque(false);

        painelContadores.add(criarCartao("VÁLIDOS", lblValidos));
        painelContadores.add(criarCartao("BRANCOS", lblBrancos));
        painelContadores.add(criarCartao("NULOS", lblNulos));

        JPanel painelTotal = new JPanel(new BorderLayout());
        painelTotal.setBackground(new Color(224, 235, 245));
        painelTotal.setBorder(
            BorderFactory.createEmptyBorder(12, 20, 12, 20)
        );

        JLabel textoTotal = new JLabel("TOTAL DE VOTOS");
        textoTotal.setFont(new Font("Arial", Font.BOLD, 18));

        lblTotal.setFont(new Font("Arial", Font.BOLD, 28));
        lblTotal.setForeground(azulEscuro);

        painelTotal.add(textoTotal, BorderLayout.WEST);
        painelTotal.add(lblTotal, BorderLayout.EAST);

        JPanel parteInferior = new JPanel(new BorderLayout(0, 12));
        parteInferior.setOpaque(false);
        parteInferior.add(painelContadores, BorderLayout.NORTH);
        parteInferior.add(painelTotal, BorderLayout.SOUTH);

        JPanel conteudo = new JPanel(new BorderLayout(10, 15));
        conteudo.setOpaque(false);
        conteudo.add(lblCargo, BorderLayout.NORTH);
        conteudo.add(rolagem, BorderLayout.CENTER);
        conteudo.add(parteInferior, BorderLayout.SOUTH);

        lblMensagem = new JLabel(
            "Projeto acadêmico - Resultados de uma simulação educativa",
            SwingConstants.CENTER
        );
        lblMensagem.setFont(new Font("Arial", Font.PLAIN, 12));
        lblMensagem.setForeground(new Color(90, 100, 110));

        principal.add(parteSuperior, BorderLayout.NORTH);
        principal.add(conteudo, BorderLayout.CENTER);
        principal.add(lblMensagem, BorderLayout.SOUTH);

        setContentPane(principal);
    }

    private void configurarBotao(JButton botao, Color cor) {
        botao.setBackground(cor);
        botao.setForeground(Color.WHITE);
        botao.setFont(new Font("Arial", Font.BOLD, 17));
        botao.setFocusable(false);
        botao.setPreferredSize(new Dimension(200, 48));
    }

    private JPanel criarCartao(String titulo, JLabel valor) {

        JPanel cartao = new JPanel(new BorderLayout(5, 5));
        cartao.setBackground(Color.WHITE);
        cartao.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                    new Color(210, 220, 230)
                ),
                BorderFactory.createEmptyBorder(12, 8, 12, 8)
            )
        );

        JLabel descricao = new JLabel(titulo, SwingConstants.CENTER);
        descricao.setFont(new Font("Arial", Font.BOLD, 13));

        valor.setFont(new Font("Arial", Font.BOLD, 28));
        valor.setForeground(azulEscuro);

        cartao.add(valor, BorderLayout.CENTER);
        cartao.add(descricao, BorderLayout.SOUTH);

        return cartao;
    }

    private void mostrarResultados(String cargo) {

        lblCargo.setText("Consultando " + cargo.replace("_", " ") + "...");
        lblMensagem.setText("Consultando o Firebase...");

        modeloTabela.setRowCount(0);

        btnDeputado.setEnabled(false);
        btnPresidente.setEnabled(false);

        SwingWorker<ResultadoConsulta, Void> consulta =
            new SwingWorker<>() {

            @Override
            protected ResultadoConsulta doInBackground()
                    throws Exception {

                QuerySnapshot resultado = FirebaseService.getDb()
                    .collection("votos")
                    .whereEqualTo("cargo", cargo)
                    .get()
                    .get();

                ResultadoConsulta dados = new ResultadoConsulta();

                for (QueryDocumentSnapshot documento
                        : resultado.getDocuments()) {

                    String tipo = documento.getString("tipo");
                    String numero = documento.getString("numeroCandidato");

                    if ("VALIDO".equals(tipo)) {
                        dados.validos++;

                        if (numero != null) {
                            dados.votosCandidatos.put(
                                numero,
                                dados.votosCandidatos.getOrDefault(
                                    numero, 0
                                ) + 1
                            );
                        }

                    } else if ("BRANCO".equals(tipo)) {
                        dados.brancos++;

                    } else if ("NULO".equals(tipo)) {
                        dados.nulos++;
                    }
                }

                return dados;
            }

            @Override
            protected void done() {

                try {
                    ResultadoConsulta dados = get();

                    lblCargo.setText(
                        "RESULTADOS - " + cargo.replace("_", " ")
                    );

                    for (Map.Entry<String, Integer> entrada
                            : dados.votosCandidatos.entrySet()) {

                        modeloTabela.addRow(new Object[]{
                            entrada.getKey(),
                            entrada.getValue()
                        });
                    }

                    lblValidos.setText(String.valueOf(dados.validos));
                    lblBrancos.setText(String.valueOf(dados.brancos));
                    lblNulos.setText(String.valueOf(dados.nulos));

                    int total = dados.validos
                        + dados.brancos + dados.nulos;

                    lblTotal.setText(String.valueOf(total));

                    lblMensagem.setText(
                        "Resultados atualizados - Simulação educativa"
                    );

                } catch (Exception erro) {

                    lblCargo.setText("Erro ao consultar resultados");
                    lblMensagem.setText(
                        "Não foi possível consultar o Firebase."
                    );

                    JOptionPane.showMessageDialog(
                        TelaResultado.this,
                        "Erro ao consultar resultados no Firebase."
                    );

                    erro.printStackTrace();

                } finally {
                    btnDeputado.setEnabled(true);
                    btnPresidente.setEnabled(true);
                }
            }
        };

        consulta.execute();
    }

    // Classe auxiliar para armazenar a contagem
    private static class ResultadoConsulta {

        int validos = 0;
        int brancos = 0;
        int nulos = 0;

        Map<String, Integer> votosCandidatos = new TreeMap<>();
    }
}
