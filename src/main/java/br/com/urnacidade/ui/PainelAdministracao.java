package br.com.urnacidade.ui;

import br.com.urnacidade.dados.FirebaseService;
import br.com.urnacidade.dados.RepositorioUrna;
import br.com.urnacidade.modelo.Apuracao;
import br.com.urnacidade.modelo.Candidato;
import br.com.urnacidade.modelo.Cargo;
import br.com.urnacidade.ui.componentes.Avatar;
import br.com.urnacidade.ui.componentes.Botao;
import br.com.urnacidade.ui.componentes.Cartao;
import br.com.urnacidade.ui.componentes.ColunaLayout;
import br.com.urnacidade.ui.componentes.Etiqueta;
import br.com.urnacidade.ui.componentes.GradeLayout;
import br.com.urnacidade.ui.componentes.Icone;
import br.com.urnacidade.ui.componentes.Pagina;
import br.com.urnacidade.ui.componentes.Tema;
import br.com.urnacidade.ui.componentes.Ui;

import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingWorker;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.Window;

/** Cadastro de candidatos, informações dos cargos e da conexão, e reinício da apuração. */
public class PainelAdministracao extends Pagina {

    private final RepositorioUrna repositorio;
    private final JPanel listaCandidatos = Ui.coluna(4);
    private final JPanel infoConexao = Ui.coluna(8);

    public PainelAdministracao(RepositorioUrna repositorio) {
        super(1080);
        this.repositorio = repositorio;
        JPanel c = getConteudo();

        JPanel topo = Ui.coluna(10);
        topo.add(Ui.sobrelinha("Painel do mesário"));
        topo.add(Ui.rotulo("Administração da urna", Tema.titulo(42), Tema.TINTA));
        topo.add(Ui.paragrafo("Cadastre os candidatos fictícios e seus números. Tudo é salvo no banco de dados e aparece na urna na hora.", 16, Tema.SUAVE));
        c.add(topo);

        JPanel linha = Ui.transparente(new GradeLayout(2, 380, 20, 20));
        linha.add(cartaoCargos());
        Cartao conexao = new Cartao(new ColunaLayout(14));
        conexao.add(titulo(Icone.Tipo.BANCO, "Conexão", null));
        conexao.add(infoConexao);
        linha.add(conexao);
        c.add(linha);

        Cartao candidatos = new Cartao(new ColunaLayout(14));
        Botao novo = new Botao("Novo candidato", Botao.Estilo.PRIMARIO, Icone.Tipo.MAIS);
        novo.addActionListener(e -> abrirDialogo(null));
        Botao enviarFotos = new Botao("Salvar fotos da pasta no banco", Botao.Estilo.SECUNDARIO, Icone.Tipo.CAMERA);
        enviarFotos.setToolTipText("Pega as imagens da pasta \"fotos\" (ex.: deputado_1234.jpg) e grava no Firestore");
        enviarFotos.addActionListener(e -> enviarFotosDaPasta());
        candidatos.add(titulo(Icone.Tipo.PESSOAS, "Candidatos", Ui.linha(10, enviarFotos, novo)));
        candidatos.add(Ui.paragrafo("O número é o que o eleitor digita na urna. Use apenas candidatos e partidos fictícios.", 14, Tema.SUAVE));
        candidatos.add(listaCandidatos);
        c.add(candidatos);

        c.add(cartaoZerar());

        repositorio.adicionarOuvinte(this::atualizar);
        atualizar();
    }

    private static JComponent titulo(Icone.Tipo icone, String texto, JComponent direita) {
        JLabel t = Ui.rotulo(texto, Tema.fonte(Font.BOLD, 19), Tema.TINTA);
        t.setIcon(new Icone(icone, 20, Tema.PRIMARIA));
        t.setIconTextGap(10);
        return Ui.extremos(t, direita);
    }

    private JComponent cartaoCargos() {
        Cartao cartao = new Cartao(new ColunaLayout(12));
        cartao.add(titulo(Icone.Tipo.URNA, "Cargos", null));
        cartao.add(Ui.paragrafo("A ordem define a sequência de votação na urna.", 14, Tema.SUAVE));
        for (Cargo cargo : Cargo.values()) {
            JPanel p = Ui.transparente(new BorderLayout(12, 0));
            JLabel ordem = Ui.rotulo(String.valueOf(cargo.getOrdem()), Tema.fonte(Font.BOLD, 14), Tema.PRIMARIA);
            ordem.setHorizontalAlignment(JLabel.CENTER);
            JPanel seloOrdem = new Cartao(new BorderLayout()).fundo(Tema.PRIMARIA_CLARA).borda(null).semSombra().raio(10).margem(6, 10, 8);
            seloOrdem.add(ordem);
            p.add(seloOrdem, BorderLayout.WEST);
            JPanel textos = Ui.transparente(new BorderLayout());
            textos.add(Ui.rotulo(cargo.getNome(), Tema.fonte(Font.BOLD, 15), Tema.TINTA), BorderLayout.NORTH);
            textos.add(Ui.rotulo(cargo.getDigitos() + " dígitos · sistema " + cargo.getSistema().toLowerCase(),
                    Tema.fonte(Font.PLAIN, 13), Tema.SUAVE), BorderLayout.CENTER);
            p.add(textos, BorderLayout.CENTER);
            cartao.add(p);
        }
        return cartao;
    }

    private JComponent cartaoZerar() {
        Cartao cartao = new Cartao(new BorderLayout(20, 0)).borda(Tema.alfa(Tema.PERIGO, 70)).fundo(new Color(0xFFFBFB));
        JPanel textos = Ui.coluna(6);
        JLabel t = Ui.rotulo("Zerar apuração", Tema.fonte(Font.BOLD, 19), Tema.PERIGO);
        t.setIcon(new Icone(Icone.Tipo.ALERTA, 20, Tema.PERIGO));
        t.setIconTextGap(10);
        textos.add(t);
        textos.add(Ui.paragrafo("Apaga todos os votos e sessões do banco de dados para começar uma nova oficina. "
                + "Os candidatos são mantidos. Esta ação não pode ser desfeita.", 14, Tema.TEXTO));
        cartao.add(textos, BorderLayout.CENTER);
        Botao zerar = new Botao("Zerar votos", Botao.Estilo.PERIGO, Icone.Tipo.LIXEIRA);
        zerar.addActionListener(e -> zerar());
        JPanel base = Ui.transparente(new BorderLayout());
        base.add(zerar, BorderLayout.CENTER);
        JPanel centro = Ui.transparente(new java.awt.GridBagLayout());
        centro.add(base);
        cartao.add(centro, BorderLayout.EAST);
        return cartao;
    }

    private void atualizar() {
        infoConexao.removeAll();
        Etiqueta estado;
        switch (repositorio.getEstado()) {
            case CONECTADO: estado = new Etiqueta("CONECTADO", Tema.SUCESSO, Tema.SUCESSO_CLARO).ponto(Tema.SUCESSO); break;
            case DEMONSTRACAO: estado = new Etiqueta("MODO DEMONSTRAÇÃO", Tema.ALERTA, Tema.ALERTA_CLARO).ponto(Tema.ALERTA); break;
            case ERRO: estado = new Etiqueta("ERRO", Tema.PERIGO, Tema.PERIGO_CLARO).ponto(Tema.PERIGO); break;
            default: estado = new Etiqueta("CONECTANDO", Tema.ALERTA, Tema.ALERTA_CLARO);
        }
        infoConexao.add(Ui.linha(0, estado));
        infoConexao.add(info("Fonte", repositorio.getDescricaoFonte()));
        if (repositorio.getEstado() == RepositorioUrna.Estado.DEMONSTRACAO) {
            infoConexao.add(Ui.paragrafo("Os votos ficam só na memória e somem ao fechar o programa. "
                    + "Configure a credencial do Firebase e abra de novo para gravar na nuvem.", 13.5f, Tema.ALERTA));
        } else if (FirebaseService.getCaminhoCredencial() != null) {
            infoConexao.add(info("Credencial", new java.io.File(FirebaseService.getCaminhoCredencial()).getName()));
        }
        infoConexao.add(info("Coleções", "candidatos · votos · votacoes"));
        if (repositorio.getEstado() == RepositorioUrna.Estado.ERRO) {
            infoConexao.add(Ui.paragrafo(repositorio.getMensagemErro(), 13, Tema.PERIGO));
        }

        listaCandidatos.removeAll();
        Apuracao apuracao = repositorio.getApuracao();
        for (Cargo cargo : Cargo.values()) {
            JLabel grupo = Ui.sobrelinha(cargo.getNome());
            grupo.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 0, 4, 0));
            listaCandidatos.add(grupo);
            java.util.List<Candidato> lista = repositorio.getCandidatos(cargo);
            if (lista.isEmpty()) {
                listaCandidatos.add(Ui.rotulo("Nenhum candidato cadastrado.", Tema.fonte(Font.PLAIN, 14), Tema.SUAVE));
            }
            for (Candidato cand : lista) listaCandidatos.add(linhaCandidato(cand, votosDe(apuracao, cand)));
        }
        getConteudo().revalidate();
        repaint();
    }

    private static long votosDe(Apuracao a, Candidato c) {
        for (Apuracao.Linha l : a.getResultado(c.getCargo()).getLinhas()) {
            if (l.getCandidato() != null && l.getNumero().equals(c.getNumero())) return l.getVotos();
        }
        return 0;
    }

    private static JComponent info(String rotulo, String valor) {
        JPanel p = Ui.transparente(new BorderLayout(10, 0));
        JLabel r = Ui.rotulo(rotulo, Tema.fonte(Font.PLAIN, 13.5f), Tema.SUAVE);
        r.setPreferredSize(new java.awt.Dimension(84, r.getPreferredSize().height));
        p.add(r, BorderLayout.WEST);
        p.add(Ui.rotulo(valor, Tema.fonte(Font.BOLD, 13.5f), Tema.TINTA), BorderLayout.CENTER);
        return p;
    }

    private JComponent linhaCandidato(Candidato c, long votos) {
        Cartao linha = new Cartao(new BorderLayout(14, 0)).semSombra().raio(14).margem(10, 12, 12).borda(Tema.BORDA);
        Etiqueta numero = new Etiqueta(c.getNumero(), Color.WHITE, Tema.TINTA);
        numero.setFont(Tema.mono(Font.BOLD, 13));
        numero.largura(66);
        Avatar foto = new Avatar(40, 40, 12);
        foto.setCandidato(c);
        JPanel esquerda = Ui.transparente(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 10, 0));
        esquerda.add(numero);
        esquerda.add(foto);
        linha.add(esquerda, BorderLayout.WEST);

        JPanel textos = Ui.transparente(new BorderLayout(0, 1));
        textos.add(Ui.rotulo(c.getNome(), Tema.fonte(Font.BOLD, 15), Tema.TINTA), BorderLayout.NORTH);
        String sub = c.getPartido() + (c.getDetalhe().isEmpty() ? "" : " · " + c.getDetalhe());
        textos.add(Ui.rotulo(sub, Tema.fonte(Font.PLAIN, 13), Tema.SUAVE), BorderLayout.CENTER);
        linha.add(textos, BorderLayout.CENTER);

        Botao editar = new Botao("", Botao.Estilo.SECUNDARIO, Icone.Tipo.LAPIS).margem(9, 10);
        editar.setToolTipText("Editar");
        editar.addActionListener(e -> abrirDialogo(c));
        Botao excluir = new Botao("", Botao.Estilo.PERIGO_SUAVE, Icone.Tipo.LIXEIRA).margem(9, 10);
        excluir.setToolTipText("Excluir");
        excluir.addActionListener(e -> excluir(c));
        JLabel qtd = Ui.rotulo(votos + (votos == 1 ? " voto" : " votos"), Tema.fonte(Font.PLAIN, 13), Tema.SUAVE);
        JPanel acoes = Ui.transparente(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 8, 0));
        acoes.add(qtd);
        acoes.add(Ui.espacoH(6));
        acoes.add(editar);
        acoes.add(excluir);
        linha.add(acoes, BorderLayout.EAST);
        return linha;
    }

    private void abrirDialogo(Candidato existente) {
        Window dono = javax.swing.SwingUtilities.getWindowAncestor(this);
        new DialogoCandidato(dono, repositorio, existente).setVisible(true);
    }

    private void excluir(Candidato c) {
        int r = JOptionPane.showConfirmDialog(this,
                "Excluir " + c.getNome() + " (" + c.getNumero() + ") de " + c.getCargo().getNome() + "?\n"
                        + "Votos já registrados para este número continuam na apuração como \"candidato removido\".",
                "Excluir candidato", JOptionPane.OK_CANCEL_OPTION, JOptionPane.WARNING_MESSAGE);
        if (r != JOptionPane.OK_OPTION) return;
        executar(() -> repositorio.excluirCandidato(c), "Não foi possível excluir");
    }

    private void zerar() {
        String digitado = JOptionPane.showInputDialog(this,
                "Isto apaga TODOS os " + repositorio.getQuantidadeVotos() + " votos e " + repositorio.getSessoes()
                        + " sessões.\nPara confirmar, digite ZERAR:", "Zerar apuração", JOptionPane.WARNING_MESSAGE);
        if (digitado == null) return;
        if (!"ZERAR".equals(digitado.trim().toUpperCase())) {
            JOptionPane.showMessageDialog(this, "Texto diferente de ZERAR. Nada foi apagado.");
            return;
        }
        executar(repositorio::zerarApuracao, "Não foi possível zerar a apuração");
    }

    /**
     * Para cada candidato que tem imagem na pasta "fotos", reduz a imagem e grava
     * no campo "foto" do documento no Firestore. Assim a foto aparece em qualquer computador.
     */
    private void enviarFotosDaPasta() {
        java.util.List<Candidato> comArquivo = new java.util.ArrayList<>();
        StringBuilder lista = new StringBuilder();
        for (Candidato c : repositorio.getCandidatos()) {
            java.io.File f = Avatar.arquivoLocal(c);
            if (f != null) {
                comArquivo.add(c);
                lista.append("\n  • ").append(c.getNome()).append(" (").append(c.getNumero()).append(") ← ").append(f.getName());
            }
        }
        if (comArquivo.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nenhuma imagem encontrada na pasta:\n" + br.com.urnacidade.Pastas.localizar("fotos").getAbsolutePath()
                    + "\n\nUse o id do documento ou o número no nome do arquivo, ex.: deputado_1234.jpg ou 15.png",
                    "Salvar fotos", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int r = JOptionPane.showConfirmDialog(this, "Salvar estas fotos no banco de dados?" + lista
                        + "\n\nA foto atual desses candidatos será substituída.",
                "Salvar fotos da pasta", JOptionPane.OK_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (r != JOptionPane.OK_OPTION) return;
        executar(() -> {
            for (Candidato c : comArquivo) {
                java.awt.image.BufferedImage img = javax.imageio.ImageIO.read(Avatar.arquivoLocal(c));
                if (img == null) continue;
                String extra = c instanceof br.com.urnacidade.modelo.DeputadoFederal
                        ? ((br.com.urnacidade.modelo.DeputadoFederal) c).getEstado()
                        : c instanceof br.com.urnacidade.modelo.Presidente ? ((br.com.urnacidade.modelo.Presidente) c).getPlanoGoverno() : "";
                Candidato comFoto = Candidato.criar(c.getCargo(), c.getNome(), c.getNumero(), c.getPartido(),
                        FotoUtil.paraBase64(img), c.getDescricao(), extra);
                comFoto.setIdDocumento(c.getIdDocumento());
                repositorio.salvarCandidato(comFoto, c);
            }
            Avatar.limparCache();
            javax.swing.SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(this,
                    comArquivo.size() + " foto(s) salva(s) no banco de dados.", "Salvar fotos", JOptionPane.INFORMATION_MESSAGE));
        }, "Não foi possível salvar as fotos");
    }

    private interface Tarefa { void executar() throws Exception; }

    private void executar(Tarefa tarefa, String erro) {
        new SwingWorker<Void, Void>() {
            @Override protected Void doInBackground() throws Exception { tarefa.executar(); return null; }
            @Override protected void done() {
                try {
                    get();
                } catch (Exception ex) {
                    Throwable causa = ex.getCause() != null ? ex.getCause() : ex;
                    JOptionPane.showMessageDialog(PainelAdministracao.this, erro + ":\n" + causa.getMessage(),
                            "Administração", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }
}
