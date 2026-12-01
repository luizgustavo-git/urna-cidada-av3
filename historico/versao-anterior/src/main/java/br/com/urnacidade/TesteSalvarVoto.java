package br.com.urnacidade;

public class TesteSalvarVoto {
    public static void main(String[] args) {

        try {
            FirebaseService.conectar();

            Voto voto = new Voto(
                "DEPUTADO_FEDERAL",
                "1234",
                TipoVoto.VALIDO
            );

            FirebaseService.salvarVoto(voto);

            System.out.println("Teste finalizado!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
