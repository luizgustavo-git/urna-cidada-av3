package br.com.urnacidade;

import javax.swing.SwingUtilities;

public class TesteResultado {
   public static void main(String[] args) {
        try {
            FirebaseService.conectar();

            SwingUtilities.invokeLater(() -> new TelaResultado());

        } catch (Exception erro) {
            System.out.println("Erro ao conectar ao Firebase:");
            erro.printStackTrace();
        }
    }
}