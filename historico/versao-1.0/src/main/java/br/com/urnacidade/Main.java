package br.com.urnacidade;

import javax.swing.*;
import java.awt.*;

public class Main {
    public static void main(String[] args) {

        try {
            FirebaseService.conectar();

            SwingUtilities.invokeLater(() -> criarMenu());

        } catch (Exception erro) {
            System.out.println("Erro ao conectar ao Firebase:");
            erro.printStackTrace();
        }
    }

    private static void criarMenu() {

        JFrame janela = new JFrame("Urna Cidadã - Menu Principal");
        janela.setSize(600, 520);
        janela.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        janela.setLocationRelativeTo(null);
        janela.setLayout(new BorderLayout());

        Color azulEscuro = new Color(24, 57, 87);
        Color azul = new Color(36, 108, 155);
        Color verde = new Color(47, 121, 90);

        JPanel cabecalho = new JPanel(new GridLayout(2, 1));
        cabecalho.setBackground(azulEscuro);
        cabecalho.setBorder(
            BorderFactory.createEmptyBorder(25, 15, 25, 15)
        );

        JLabel titulo = new JLabel(
            "URNA CIDADÃ", SwingConstants.CENTER
        );
        titulo.setFont(new Font("Arial", Font.BOLD, 34));
        titulo.setForeground(Color.WHITE);

        JLabel subtitulo = new JLabel(
            "SIMULAÇÃO EDUCATIVA DO VOTO ELETRÔNICO",
            SwingConstants.CENTER
        );
        subtitulo.setFont(new Font("Arial", Font.PLAIN, 14));
        subtitulo.setForeground(Color.WHITE);

        cabecalho.add(titulo);
        cabecalho.add(subtitulo);

        JPanel painelCentral = new JPanel(new BorderLayout(10, 20));
        painelCentral.setBackground(new Color(240, 244, 248));
        painelCentral.setBorder(
            BorderFactory.createEmptyBorder(25, 70, 25, 70)
        );

        JLabel mensagem = new JLabel(
            "Escolha uma opção para continuar",
            SwingConstants.CENTER
        );
        mensagem.setFont(new Font("Arial", Font.BOLD, 18));

        JPanel painelBotoes = new JPanel(
            new GridLayout(3, 1, 10, 15)
        );
        painelBotoes.setOpaque(false);

        JButton iniciar = new JButton("INICIAR VOTAÇÃO");
        JButton resultados = new JButton("CONSULTAR RESULTADOS");
        JButton sair = new JButton("SAIR");

        configurarBotao(iniciar, azul, Color.WHITE);
        configurarBotao(resultados, verde, Color.WHITE);
        configurarBotao(sair, new Color(220, 225, 230), Color.BLACK);

        iniciar.addActionListener(e -> new TelaUrna());

        resultados.addActionListener(e -> new TelaResultado());

        sair.addActionListener(e -> {
            int resposta = JOptionPane.showConfirmDialog(
                janela,
                "Deseja realmente sair?",
                "Confirmação",
                JOptionPane.YES_NO_OPTION
            );

            if (resposta == JOptionPane.YES_OPTION) {
                janela.dispose();
            }
        });

        painelBotoes.add(iniciar);
        painelBotoes.add(resultados);
        painelBotoes.add(sair);

        painelCentral.add(mensagem, BorderLayout.NORTH);
        painelCentral.add(painelBotoes, BorderLayout.CENTER);

        JLabel rodape = new JLabel(
            "Projeto acadêmico - Candidatos fictícios - Sem vínculo partidário",
            SwingConstants.CENTER
        );
        rodape.setFont(new Font("Arial", Font.PLAIN, 12));
        rodape.setBorder(
            BorderFactory.createEmptyBorder(12, 5, 12, 5)
        );

        janela.add(cabecalho, BorderLayout.NORTH);
        janela.add(painelCentral, BorderLayout.CENTER);
        janela.add(rodape, BorderLayout.SOUTH);

        janela.setVisible(true);
    }

    private static void configurarBotao(
            JButton botao, Color fundo, Color texto) {

        botao.setFont(new Font("Arial", Font.BOLD, 18));
        botao.setBackground(fundo);
        botao.setForeground(texto);
        botao.setFocusPainted(false);
        botao.setCursor(
            new Cursor(Cursor.HAND_CURSOR)
        );
    }
}