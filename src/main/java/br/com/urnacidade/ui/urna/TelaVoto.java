package br.com.urnacidade.ui.urna;

import br.com.urnacidade.modelo.Candidato;
import br.com.urnacidade.modelo.Cargo;
import br.com.urnacidade.ui.componentes.Avatar;
import br.com.urnacidade.ui.componentes.Etiqueta;
import br.com.urnacidade.ui.componentes.Tema;
import br.com.urnacidade.ui.componentes.Ui;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;

/** Tela de votação, inspirada no layout da urna eletrônica brasileira. */
public class TelaVoto extends JPanel {

    private final JLabel cargo = Ui.rotulo("", Tema.titulo(32), Tema.TINTA);
    private final Etiqueta etapa = new Etiqueta("CARGO 1 DE 2", Tema.PRIMARIA, Tema.PRIMARIA_CLARA);
    private final DigitosVisor digitos = new DigitosVisor();
    private final JPanel linhaNumero;
    private final JLabel nome = valor(), partido = valor(), detalhe = Ui.rotulo(" ", Tema.fonte(Font.PLAIN, 15.5f), Tema.TEXTO);
    private final JPanel linhaNome, linhaPartido, linhaDetalhe;
    private final JLabel avisoPequeno = Ui.rotulo(" ", Tema.sobrelinha(13), Tema.PERIGO);
    private final JLabel avisoGrande = Ui.rotulo(" ", Tema.titulo(40), Tema.TINTA);
    private final Avatar foto = new Avatar(132, 162, 14);
    private final JLabel legendaFoto = Ui.rotulo(" ", Tema.sobrelinha(10), Tema.SUAVE);
    private final JPanel blocoFoto;
    private final JPanel rodape = Ui.transparente(new BorderLayout());
    private final JLabel dica = Ui.rotulo(" ", Tema.fonte(Font.PLAIN, 14), Tema.SUAVE);
    private final JPanel instrucoes;
    private final Timer piscar;

    public TelaVoto() {
        super(new BorderLayout(0, 10));
        setOpaque(false);

        // topo: "SEU VOTO PARA" + etapa, e o nome do cargo
        JPanel topo = Ui.transparente(new BorderLayout());
        topo.add(Ui.rotulo("SEU VOTO PARA", Tema.sobrelinha(12), Tema.SUAVE), BorderLayout.WEST);
        topo.add(etapa, BorderLayout.EAST);
        cargo.setHorizontalAlignment(SwingConstants.LEFT);
        JPanel cabecalho = Ui.transparente(new BorderLayout(0, 4));
        cabecalho.add(topo, BorderLayout.NORTH);
        cabecalho.add(cargo, BorderLayout.CENTER);
        add(cabecalho, BorderLayout.NORTH);

        // centro: número, nome, partido e avisos
        JPanel info = new JPanel();
        info.setOpaque(false);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        linhaNumero = campo("Número:", digitos);
        info.add(linhaNumero);
        info.add(Box.createVerticalStrut(16));
        linhaNome = campo("Nome:", nome);
        linhaPartido = campo("Partido:", partido);
        linhaDetalhe = campo("", detalhe);
        info.add(linhaNome);
        info.add(Box.createVerticalStrut(6));
        info.add(linhaPartido);
        info.add(Box.createVerticalStrut(6));
        info.add(linhaDetalhe);
        info.add(Box.createVerticalStrut(8));
        avisoPequeno.setAlignmentX(Component.LEFT_ALIGNMENT);
        avisoGrande.setAlignmentX(Component.LEFT_ALIGNMENT);
        info.add(avisoPequeno);
        info.add(avisoGrande);

        blocoFoto = Ui.transparente(new BorderLayout(0, 6));
        blocoFoto.add(foto, BorderLayout.CENTER);
        legendaFoto.setHorizontalAlignment(SwingConstants.CENTER);
        blocoFoto.add(legendaFoto, BorderLayout.SOUTH);
        JPanel fotoAlinhada = Ui.transparente(new BorderLayout());
        fotoAlinhada.add(blocoFoto, BorderLayout.NORTH);

        JPanel centro = Ui.transparente(new BorderLayout(16, 0));
        centro.setBorder(BorderFactory.createEmptyBorder(14, 0, 0, 0));
        centro.add(info, BorderLayout.CENTER);
        centro.add(fotoAlinhada, BorderLayout.EAST);
        add(centro, BorderLayout.CENTER);

        // rodapé com instruções, como na urna real
        instrucoes = Ui.transparente(new BorderLayout(0, 6));
        instrucoes.add(Ui.rotulo("Aperte a tecla:", Tema.fonte(Font.BOLD, 13.5f), Tema.TEXTO), BorderLayout.NORTH);
        JPanel teclas = new JPanel();
        teclas.setOpaque(false);
        teclas.setLayout(new BoxLayout(teclas, BoxLayout.Y_AXIS));
        teclas.add(instrucao(new Etiqueta("CONFIRMA", Color.WHITE, Tema.TECLA_CONFIRMA), "para CONFIRMAR este voto"));
        teclas.add(Box.createVerticalStrut(5));
        teclas.add(instrucao(new Etiqueta("CORRIGE", Color.WHITE, Tema.TECLA_CORRIGE), "para REINICIAR este voto"));
        instrucoes.add(teclas, BorderLayout.CENTER);

        rodape.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Tema.BORDA),
                BorderFactory.createEmptyBorder(12, 0, 0, 0)));
        add(rodape, BorderLayout.SOUTH);

        piscar = new Timer(520, e -> avisoGrande.setVisible(!avisoGrande.isVisible()));
    }

    private static JLabel valor() {
        return Ui.rotulo(" ", Tema.fonte(Font.BOLD, 19), Tema.TINTA);
    }

    private static JPanel campo(String rotulo, Component valor) {
        JPanel p = Ui.transparente(new BorderLayout());
        JLabel r = Ui.rotulo(rotulo, Tema.fonte(Font.PLAIN, 15), Tema.SUAVE);
        r.setPreferredSize(new java.awt.Dimension(82, r.getPreferredSize().height));
        p.add(r, BorderLayout.WEST);
        if (valor instanceof JLabel) {
            p.add(valor, BorderLayout.CENTER);   // texto longo termina com "…"
        } else {
            JPanel v = Ui.transparente(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 0, 0));
            v.add(valor);
            p.add(v, BorderLayout.CENTER);
        }
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, valor.getPreferredSize().height + 4));
        return p;
    }

    private static JPanel instrucao(Etiqueta tecla, String texto) {
        tecla.setPreferredSize(new java.awt.Dimension(104, tecla.getPreferredSize().height));
        JPanel p = Ui.linha(10, tecla, Ui.rotulo(texto, Tema.fonte(Font.PLAIN, 14), Tema.TEXTO));
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        return p;
    }

    /**
     * Redesenha a tela conforme o estado atual do voto.
     * @param candidato candidato encontrado (null se não existir ou se ainda está digitando)
     */
    public void mostrar(Cargo c, int etapaAtual, int totalEtapas, String numero,
                        boolean branco, Candidato candidato, String dicaTexto) {
        cargo.setText(c.getNome().toUpperCase());
        etapa.definir("CARGO " + etapaAtual + " DE " + totalEtapas, Tema.PRIMARIA, Tema.PRIMARIA_CLARA, null);
        digitos.definir(c.getDigitos(), numero);

        boolean completo = numero.length() == c.getDigitos();
        boolean nulo = completo && candidato == null;
        boolean valido = completo && candidato != null;

        linhaNumero.setVisible(!branco);
        linhaNome.setVisible(valido);
        linhaPartido.setVisible(valido);
        linhaDetalhe.setVisible(valido && !candidato.getDetalhe().isEmpty());
        blocoFoto.setVisible(!branco && !nulo);

        if (valido) {
            nome.setText(candidato.getNome());
            partido.setText(candidato.getPartido());
            detalhe.setText(candidato.getDetalhe());
            foto.setCandidato(candidato);
            legendaFoto.setText(c.getNome().toUpperCase());
        } else {
            foto.setCandidato(null);
            legendaFoto.setText(" ");
        }

        piscar.stop();
        avisoGrande.setVisible(true);
        if (branco) {
            avisoPequeno.setText(" ");
            avisoGrande.setText("VOTO EM BRANCO");
            avisoGrande.setForeground(Tema.TINTA);
        } else if (nulo) {
            avisoPequeno.setText("NÚMERO ERRADO");
            avisoGrande.setText("VOTO NULO");
            avisoGrande.setForeground(Tema.PERIGO);
            piscar.start();
        } else {
            avisoPequeno.setText(" ");
            avisoGrande.setText(" ");
        }

        rodape.removeAll();
        boolean pronto = branco || completo;
        if (dicaTexto != null && !dicaTexto.isEmpty()) {
            dica.setText(dicaTexto);
            dica.setForeground(Tema.ALERTA);
            rodape.add(dica, BorderLayout.NORTH);
        }
        if (pronto) {
            rodape.add(instrucoes, BorderLayout.CENTER);
        } else if (dicaTexto == null || dicaTexto.isEmpty()) {
            dica.setText("Digite o número do candidato no teclado ao lado. Para votar em branco, aperte BRANCO.");
            dica.setForeground(Tema.SUAVE);
            rodape.add(dica, BorderLayout.NORTH);
        }
        revalidate();
        repaint();
    }
}
