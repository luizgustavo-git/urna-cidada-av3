package br.com.urnacidade.ui;

import br.com.urnacidade.ui.componentes.Botao;
import br.com.urnacidade.ui.componentes.Cartao;
import br.com.urnacidade.ui.componentes.ColunaLayout;
import br.com.urnacidade.ui.componentes.Etiqueta;
import br.com.urnacidade.ui.componentes.GradeLayout;
import br.com.urnacidade.ui.componentes.Icone;
import br.com.urnacidade.ui.componentes.Pagina;
import br.com.urnacidade.ui.componentes.Paragrafo;
import br.com.urnacidade.ui.componentes.Tema;
import br.com.urnacidade.ui.componentes.Ui;

import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;

/**
 * Módulo educativo: urna, tipos de voto, participação, fake news e deepfakes,
 * os 5 passos antes de compartilhar, quiz e relação com os ODS.
 * Linguagem pensada para estudantes do Ensino Médio.
 */
public class PainelEducacao extends Pagina {

    public PainelEducacao() {
        super(1180);
        JPanel c = getConteudo();

        JPanel topo = Ui.coluna(10);
        JLabel sobre = Ui.sobrelinha("Educação e Cidadania");
        sobre.setIcon(new Icone(Icone.Tipo.CHAPEU, 16, Tema.DESTAQUE));
        topo.add(sobre);
        topo.add(Ui.rotulo("Informação de qualidade é parte do voto", Tema.titulo(40), Tema.TINTA));
        topo.add(Ui.paragrafo("Entenda como funciona a urna eletrônica, o que significam votos válidos, brancos e nulos, "
                + "por que participar das decisões públicas e como reconhecer conteúdos falsos antes de compartilhar.", 16, Tema.SUAVE));
        c.add(topo);

        Cartao aviso = new Cartao(new BorderLayout(10, 0)).fundo(new Color(0xF8FAFD)).semSombra().raio(12).margem(12, 16, 14);
        JLabel iAviso = new JLabel(new Icone(Icone.Tipo.INFO, 18, Tema.DESTAQUE));
        JPanel iTopo = Ui.transparente(new BorderLayout());
        iTopo.add(iAviso, BorderLayout.NORTH);
        aviso.add(iTopo, BorderLayout.WEST);
        aviso.add(Ui.paragrafo("Material educativo, apartidário e sem vínculo oficial com a Justiça Eleitoral. Os candidatos da "
                + "simulação são fictícios. O objetivo é explicar o processo e fortalecer a cidadania.", 14, Tema.TEXTO), BorderLayout.CENTER);
        c.add(aviso);

        JPanel temas = Ui.transparente(new GradeLayout(2, 420, 20, 20));
        temas.add(tema(Icone.Tipo.MONITOR, "Como funciona a urna eletrônica brasileira",
                "O eleitor apresenta um documento com foto ao mesário, que confere seus dados; onde há biometria, a digital confirma a identidade.",
                "Com a urna liberada, o eleitor digita o número do candidato, cargo por cargo, e confere na tela o nome, o partido e a foto antes de confirmar.",
                "A urna não é ligada à internet nem a nenhuma rede. Cada voto é gravado na memória interna, sem identificar quem votou.",
                "Os programas passam por testes públicos e são lacrados antes da eleição. No fim do dia, a urna imprime o Boletim de Urna (BU) com os totais daquela seção."));
        temas.add(tema(Icone.Tipo.BALANCA, "Votos válidos, brancos e nulos",
                "Voto válido: o número digitado pertence a um candidato daquele cargo. Só os votos válidos definem o resultado.",
                "Voto em branco: o eleitor aperta BRANCO e confirma. Fica registrado, mas não vai para nenhum candidato.",
                "Voto nulo: o número digitado não existe (por exemplo, 00). Também fica registrado e também não vale para ninguém.",
                "Brancos e nulos não anulam a eleição nem são somados a quem está na frente — por isso o percentual é calculado sobre os válidos."));
        temas.add(tema(Icone.Tipo.PESSOAS, "Importância da participação cidadã",
                "O voto escolhe representantes, mas a cidadania continua depois da eleição: acompanhar o mandato, ler projetos e participar de audiências públicas.",
                "Cobrar transparência, fiscalizar gastos públicos e denunciar irregularidades também são formas de participar.",
                "Aos 16 anos já é possível tirar o título; aos 18, o voto passa a ser obrigatório.",
                "Debater com respeito — discordar de ideias sem atacar pessoas — mantém o espaço público saudável."));
        temas.add(tema(Icone.Tipo.LIVRO, "O que são fake news",
                "É o nome popular para conteúdos falsos ou distorcidos que imitam notícias para enganar. O termo mais preciso é desinformação.",
                "Costumam misturar um fato verdadeiro com uma parte inventada, o que deixa a mentira mais convincente.",
                "Espalham-se mais rápido quando provocam medo, raiva ou pressa — emoções que fazem a gente compartilhar sem conferir.",
                "Errar não é o mesmo que desinformar: o erro é corrigido; a desinformação é criada ou espalhada de propósito."));
        temas.add(tema(Icone.Tipo.CAMERA, "O que são deepfakes",
                "Deepfake é um vídeo, áudio ou imagem manipulado com inteligência artificial para simular alguém dizendo ou fazendo algo que nunca aconteceu.",
                "Sinais de alerta: boca fora de sincronia com o áudio, iluminação estranha, bordas borradas no rosto e voz sem respiração natural.",
                "Esses sinais nem sempre aparecem: as ferramentas evoluem rápido e muitos deepfakes são bem realistas.",
                "Por isso a regra principal não é \"confiar no olho\", e sim na fonte: quem publicou, onde, e se existe confirmação independente."));
        temas.add(tema(Icone.Tipo.LUPA, "Como identificar informações falsas",
                "Títulos apelativos, com letras maiúsculas, exclamações e pedidos de \"compartilhe urgente\" são sinal de alerta.",
                "Falta de autor, de data e de fonte para os números apresentados é outro indício comum.",
                "Desconfie de prints de conversa, áudios sem origem e imagens sem contexto: uma foto verdadeira pode ilustrar uma história falsa.",
                "Endereços parecidos com os de veículos conhecidos e perfis recém-criados também indicam risco."));
        temas.add(tema(Icone.Tipo.ESCUDO, "Como verificar fontes confiáveis",
                "Prefira veículos com histórico, equipe identificada e política de correção de erros.",
                "Para temas eleitorais, consulte os canais oficiais do Tribunal Superior Eleitoral e dos tribunais regionais.",
                "Use agências de checagem de fatos: elas investigam boatos específicos e mostram as evidências.",
                "Compare a mesma notícia em pelo menos duas fontes independentes e confira a data — muita coisa verdadeira circula fora de contexto."));
        c.add(temas);

        // cinco passos
        JPanel passosTopo = Ui.coluna(6);
        passosTopo.add(Ui.sobrelinha("Antes de compartilhar"));
        passosTopo.add(Ui.rotulo("Cinco passos contra a desinformação", Tema.titulo(30), Tema.TINTA));
        c.add(passosTopo);
        JPanel passos = Ui.transparente(new GradeLayout(5, 170, 14, 14));
        passos.add(passo(1, "Pare", "Não compartilhe no impulso. Conteúdo que provoca raiva ou medo é justamente o que pede calma."));
        passos.add(passo(2, "Identifique a fonte", "Quem publicou? É um veículo conhecido, um perfil anônimo, um print sem link? Procure o original."));
        passos.add(passo(3, "Confira o conteúdo", "Leia a matéria inteira, não só o título. Veja data, autor, números e se há links para as evidências."));
        passos.add(passo(4, "Compare", "A mesma informação aparece em outros veículos confiáveis? Busque também agências de checagem."));
        passos.add(passo(5, "Decida", "Se ainda houver dúvida, não compartilhe. Compartilhar sem certeza também espalha desinformação."));
        c.add(passos);

        // quiz
        JPanel quizTopo = Ui.coluna(6);
        quizTopo.add(Ui.sobrelinha("Quiz"));
        quizTopo.add(Ui.rotulo("Teste o que você aprendeu", Tema.titulo(30), Tema.TINTA));
        quizTopo.add(Ui.paragrafo("Cinco perguntas sobre urna, tipos de voto e desinformação.", 15, Tema.SUAVE));
        c.add(quizTopo);
        c.add(new Quiz());

        // ODS
        JPanel odsTopo = Ui.coluna(6);
        odsTopo.add(Ui.sobrelinha("Agenda 2030"));
        odsTopo.add(Ui.rotulo("Relação com os Objetivos de Desenvolvimento Sustentável", Tema.titulo(30), Tema.TINTA));
        c.add(odsTopo);
        JPanel ods = Ui.transparente(new GradeLayout(2, 420, 20, 20));
        ods.add(ods("16", "Paz, Justiça e Instituições Eficazes", new Color(0x00689D),
                "16.6 — Instituições eficazes e transparentes: mostrar, na prática, como funciona a urna fortalece a confiança na Justiça Eleitoral.",
                "16.7 — Decisões participativas e representativas: prepara jovens que vão votar pela primeira vez.",
                "16.10 — Acesso à informação: o módulo sobre fake news e deepfakes desenvolve senso crítico diante de conteúdos manipulados."));
        ods.add(ods("4", "Educação de Qualidade", new Color(0xC5192D),
                "4.7 — Educação para a cidadania: leva conteúdo prático sobre processo eleitoral e alfabetização midiática para a escola.",
                "Aproxima a universidade da educação básica por meio de oficinas com o simulador.",
                "Aplica na prática os conteúdos de Programação Orientada a Objetos, interface gráfica e banco de dados NoSQL."));
        c.add(ods);
    }

    private static JComponent tema(Icone.Tipo icone, String titulo, String... itens) {
        Cartao cartao = new Cartao(new ColunaLayout(12));
        JLabel t = Ui.rotulo(titulo, Tema.fonte(Font.BOLD, 17.5f), Tema.TINTA);
        JPanel cab = Ui.transparente(new BorderLayout(12, 0));
        cab.add(Ui.selo(icone, Tema.PRIMARIA, Tema.PRIMARIA_CLARA, 38), BorderLayout.WEST);
        cab.add(t, BorderLayout.CENTER);
        cartao.add(cab);
        for (String item : itens) cartao.add(itemComCheck(item));
        return cartao;
    }

    static JComponent itemComCheck(String texto) {
        JPanel p = Ui.transparente(new BorderLayout(10, 0)) ;
        JLabel check = new JLabel(new Icone(Icone.Tipo.CHECK, 16, Tema.SUCESSO));
        check.setVerticalAlignment(JLabel.TOP);
        check.setBorder(javax.swing.BorderFactory.createEmptyBorder(3, 0, 0, 0));
        p.add(check, BorderLayout.WEST);
        Paragrafo par = Ui.paragrafo(texto, 14.5f, Tema.TEXTO);
        p.add(par, BorderLayout.CENTER);
        return new AlturaDoTexto(p, par, 26);
    }

    /** Embrulho que calcula a altura pelo parágrafo interno (BorderLayout não sabe fazer isso sozinho). */
    private static class AlturaDoTexto extends JPanel implements br.com.urnacidade.ui.componentes.AlturaPorLargura {
        private final Paragrafo paragrafo;
        private final int recuo;
        AlturaDoTexto(JComponent conteudo, Paragrafo paragrafo, int recuo) {
            super(new BorderLayout());
            setOpaque(false);
            this.paragrafo = paragrafo;
            this.recuo = recuo;
            add(conteudo);
        }
        @Override public int alturaPara(int largura) { return paragrafo.alturaPara(largura - recuo); }
    }

    private static JComponent passo(int numero, String titulo, String texto) {
        Cartao cartao = new Cartao(new ColunaLayout(10));
        cartao.margem(18, 18, 20);
        JLabel n = Ui.rotulo(String.valueOf(numero), Tema.fonte(Font.BOLD, 15), Color.WHITE);
        n.setHorizontalAlignment(JLabel.CENTER);
        JPanel bolinha = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(java.awt.Graphics g) {
                java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
                Tema.suavizar(g2);
                g2.setColor(Tema.PRIMARIA);
                g2.fillOval(0, 0, 34, 34);
                g2.dispose();
            }
        };
        bolinha.setOpaque(false);
        bolinha.setPreferredSize(new java.awt.Dimension(34, 34));
        bolinha.add(n);
        cartao.add(Ui.linha(0, bolinha));
        cartao.add(Ui.rotulo(titulo.toUpperCase(), Tema.sobrelinha(12.5f), Tema.TINTA));
        cartao.add(Ui.paragrafo(texto, 13.5f, Tema.SUAVE));
        return cartao;
    }

    private static JComponent ods(String numero, String nome, Color cor, String... metas) {
        Cartao cartao = new Cartao(new ColunaLayout(12));
        JLabel n = Ui.rotulo(numero, Tema.titulo(26), Color.WHITE);
        n.setHorizontalAlignment(JLabel.CENTER);
        JPanel quadrado = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(java.awt.Graphics g) {
                java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
                Tema.suavizar(g2);
                g2.setColor(cor);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.dispose();
            }
        };
        quadrado.setOpaque(false);
        quadrado.setPreferredSize(new java.awt.Dimension(52, 52));
        quadrado.add(n);
        JPanel textos = Ui.transparente(new BorderLayout(0, 2));
        textos.add(Ui.rotulo("ODS " + numero, Tema.sobrelinha(11), cor), BorderLayout.NORTH);
        textos.add(Ui.rotulo(nome, Tema.fonte(Font.BOLD, 17.5f), Tema.TINTA), BorderLayout.CENTER);
        JPanel cab = Ui.transparente(new BorderLayout(14, 0));
        cab.add(quadrado, BorderLayout.WEST);
        cab.add(textos, BorderLayout.CENTER);
        cartao.add(cab);
        for (String m : metas) cartao.add(itemComCheck(m));
        return cartao;
    }

    /** Quiz interativo de 5 perguntas, com correção na hora. */
    private static class Quiz extends Cartao {
        private static final String[][] PERGUNTAS = {
            {"O que acontece com um voto em branco?", "É somado ao candidato mais votado.", "Anula a eleição inteira.", "É registrado, mas não vai para nenhum candidato.", "2",
             "O voto em branco fica registrado, mas não é contado para ninguém — nem para quem está na frente."},
            {"Você digitou um número que não existe e apertou CONFIRMA. O voto é…", "Nulo.", "Em branco.", "Válido para o partido.", "0",
             "Número inexistente gera voto nulo. A urna avisa \"NÚMERO ERRADO\" antes da confirmação."},
            {"Qual tecla permite apagar o número e recomeçar o voto do cargo?", "BRANCO", "CORRIGE", "CONFIRMA", "1",
             "CORRIGE apaga o que foi digitado para aquele cargo, antes de confirmar."},
            {"Um vídeo muito realista de um candidato chega no grupo da família. O mais seguro é…", "Compartilhar logo, porque é vídeo.",
             "Procurar a fonte original e confirmar em veículos confiáveis.", "Confiar se tiver muitas visualizações.", "1",
             "Vídeos podem ser deepfakes. A regra é verificar a fonte e buscar confirmação independente."},
            {"Qual destes é um sinal de alerta de desinformação?", "Texto com autor, data e links para as fontes.",
             "Notícia publicada por vários veículos diferentes.", "Título em letras maiúsculas pedindo \"compartilhe urgente\".", "2",
             "Apelo à pressa e à emoção é uma das marcas mais comuns da desinformação."}
        };

        private int atual, acertos;
        private boolean respondida;

        Quiz() {
            super(new ColunaLayout(16));
            margem(24, 28, 26);
            montar();
        }

        private void montar() {
            removeAll();
            if (atual >= PERGUNTAS.length) { montarResultado(); return; }
            String[] q = PERGUNTAS[atual];
            add(Ui.extremos(Ui.rotulo("PERGUNTA " + (atual + 1) + " DE " + PERGUNTAS.length, Tema.sobrelinha(11), Tema.SUAVE),
                    Ui.rotulo(acertos + (acertos == 1 ? " ACERTO" : " ACERTOS"), Tema.sobrelinha(11), Tema.SUCESSO)));
            br.com.urnacidade.ui.componentes.BarraVotos progresso = new br.com.urnacidade.ui.componentes.BarraVotos(Tema.PRIMARIA, 6);
            progresso.setValor((double) atual / PERGUNTAS.length);
            add(progresso);
            add(new Paragrafo(q[0], Tema.fonte(Font.BOLD, 19), Tema.TINTA));
            int certa = Integer.parseInt(q[4]);
            Botao[] opcoes = new Botao[3];
            for (int i = 0; i < 3; i++) {
                final int escolha = i;
                Botao b = new Botao("<html>" + (char) ('A' + i) + "&nbsp;&nbsp;&nbsp;" + PainelUrna.escapar(q[i + 1]) + "</html>", Botao.Estilo.SECUNDARIO);
                b.setFont(Tema.fonte(Font.PLAIN, 15));
                b.setHorizontalAlignment(JLabel.LEFT);
                b.margem(14, 18);
                opcoes[i] = b;
                add(b);
                b.addActionListener(e -> responder(escolha, certa, opcoes, q[5]));
            }
            revalidate();
            repaint();
        }

        private void responder(int escolha, int certa, Botao[] opcoes, String explicacao) {
            if (respondida) return;
            respondida = true;
            if (escolha == certa) acertos++;
            for (int i = 0; i < opcoes.length; i++) {
                if (i == certa) opcoes[i].cores(Tema.SUCESSO_CLARO, Tema.SUCESSO_CLARO, Tema.SUCESSO, new Color(0x166534));
                else if (i == escolha) opcoes[i].cores(Tema.PERIGO_CLARO, Tema.PERIGO_CLARO, Tema.PERIGO, new Color(0x991B1B));
                else opcoes[i].setEnabled(false);
            }
            Cartao retorno = new Cartao(new BorderLayout(10, 0)).semSombra().raio(12).margem(12, 16, 14)
                    .fundo(escolha == certa ? Tema.SUCESSO_CLARO : Tema.ALERTA_CLARO).borda(null);
            retorno.add(Ui.paragrafo((escolha == certa ? "Isso mesmo! " : "Quase! ") + explicacao, 14.5f,
                    escolha == certa ? new Color(0x166534) : new Color(0x92400E)), BorderLayout.CENTER);
            add(retorno);
            Botao proxima = new Botao(atual == PERGUNTAS.length - 1 ? "Ver resultado" : "Próxima pergunta", Botao.Estilo.PRIMARIO);
            proxima.addActionListener(e -> { atual++; respondida = false; montar(); });
            add(Ui.linha(0, proxima));
            revalidate();
            repaint();
        }

        private void montarResultado() {
            add(Ui.rotulo("RESULTADO", Tema.sobrelinha(11), Tema.SUAVE));
            add(Ui.rotulo(acertos + " de " + PERGUNTAS.length + " acertos", Tema.titulo(36),
                    acertos >= 4 ? Tema.SUCESSO : acertos >= 2 ? Tema.ALERTA : Tema.PERIGO));
            add(Ui.paragrafo(acertos == PERGUNTAS.length ? "Excelente! Você está pronto para votar com consciência e combater a desinformação."
                    : acertos >= 3 ? "Muito bem! Revise os cartões acima para fechar os pontos que faltaram."
                    : "Vale reler os cartões acima — informação de qualidade também faz parte do voto.", 15.5f, Tema.TEXTO));
            Botao refazer = new Botao("Refazer o quiz", Botao.Estilo.SECUNDARIO);
            refazer.addActionListener(e -> { atual = 0; acertos = 0; respondida = false; montar(); });
            add(Ui.linha(0, refazer));
            revalidate();
            repaint();
        }
    }
}
