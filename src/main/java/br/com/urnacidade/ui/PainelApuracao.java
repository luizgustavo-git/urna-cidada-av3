package br.com.urnacidade.ui;

import br.com.urnacidade.dados.RepositorioUrna;
import br.com.urnacidade.modelo.Apuracao;
import br.com.urnacidade.modelo.Cargo;
import br.com.urnacidade.modelo.TipoVoto;
import br.com.urnacidade.ui.componentes.Avatar;
import br.com.urnacidade.ui.componentes.BarraVotos;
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
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.io.File;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

/** Apuração completa por cargo, atualizada em tempo real. */
public class PainelApuracao extends Pagina {

    private final RepositorioUrna repositorio;
    private final JPanel indicadores = Ui.transparente(new GradeLayout(5, 160, 14, 14));
    private final JPanel cargos = Ui.transparente(new GradeLayout(2, 440, 20, 20));
    private final Map<String, BarraVotos> barras = new HashMap<>();

    public PainelApuracao(RepositorioUrna repositorio) {
        super(1280);
        this.repositorio = repositorio;
        JPanel c = getConteudo();

        JPanel textos = Ui.coluna(10);
        textos.add(Ui.linha(0, new Etiqueta("AO VIVO", Tema.SUCESSO, Tema.SUCESSO_CLARO).ponto(Tema.SUCESSO)));
        textos.add(Ui.rotulo("Apuração dos votos", Tema.titulo(42), Tema.TINTA));
        textos.add(Ui.paragrafo("Resultado parcial por cargo. Atualiza sozinho a cada voto gravado no banco de dados. "
                + "Os percentuais são calculados sobre os votos válidos — brancos e nulos não entram na conta.", 16, Tema.SUAVE));
        Botao exportar = new Botao("Exportar CSV", Botao.Estilo.SECUNDARIO, Icone.Tipo.GRAFICO);
        exportar.addActionListener(e -> exportarCsv());
        JPanel botaoBase = Ui.transparente(new BorderLayout());
        botaoBase.add(exportar, BorderLayout.SOUTH);
        JPanel topo = Ui.transparente(new BorderLayout(24, 0));
        topo.add(textos, BorderLayout.CENTER);
        topo.add(botaoBase, BorderLayout.EAST);
        c.add(topo);

        c.add(indicadores);
        c.add(cargos);

        repositorio.adicionarOuvinte(this::atualizar);
        atualizar();
    }

    private static JComponent indicador(String rotulo, long valor, Color cor, Icone.Tipo icone) {
        Cartao k = new Cartao(new BorderLayout(14, 0));
        k.margem(18, 20, 20);
        JPanel textos = Ui.transparente(new BorderLayout(0, 2));
        textos.add(Ui.rotulo(String.valueOf(valor), Tema.titulo(34), cor), BorderLayout.CENTER);
        textos.add(Ui.rotulo(rotulo.toUpperCase(), Tema.sobrelinha(10.5f), Tema.SUAVE), BorderLayout.SOUTH);
        k.add(textos, BorderLayout.CENTER);
        JPanel selo = Ui.transparente(new BorderLayout());
        selo.add(Ui.selo(icone, cor, Tema.alfa(cor, 22), 38), BorderLayout.NORTH);
        k.add(selo, BorderLayout.EAST);
        return k;
    }

    private void atualizar() {
        Apuracao a = repositorio.getApuracao();
        indicadores.removeAll();
        indicadores.add(indicador("Votos", a.getTotalVotos(), Tema.TINTA, Icone.Tipo.URNA));
        indicadores.add(indicador("Válidos", a.somar(TipoVoto.VALIDO), Tema.SUCESSO, Icone.Tipo.CHECK));
        indicadores.add(indicador("Brancos", a.somar(TipoVoto.BRANCO), new Color(0x64748B), Icone.Tipo.INFO));
        indicadores.add(indicador("Nulos", a.somar(TipoVoto.NULO), Tema.ALERTA, Icone.Tipo.X));
        indicadores.add(indicador("Eleitores", a.getSessoes(), Tema.PRIMARIA, Icone.Tipo.PESSOAS));

        cargos.removeAll();
        for (Cargo cargo : Cargo.values()) cargos.add(cartaoCargo(cargo, a.getResultado(cargo)));
        getConteudo().revalidate();
        repaint();
    }

    private JComponent cartaoCargo(Cargo cargo, Apuracao.Resultado r) {
        Cartao cartao = new Cartao(new ColunaLayout(16));
        cartao.margem(22, 24, 22);

        JPanel cab = Ui.coluna(2);
        cab.add(Ui.sobrelinha(cargo.getNome() + " · " + cargo.getSistema(), Tema.DESTAQUE));
        cab.add(Ui.rotulo("<html><span style='font-size:22px'><b>" + r.getTotal() + "</b></span>&nbsp;<span style='color:#64748B'>"
                + (r.getTotal() == 1 ? "voto" : "votos") + "</span></html>", Tema.fonte(Font.PLAIN, 14), Tema.TINTA));
        Apuracao.Linha lider = r.getLider();
        JComponent selo = lider == null
                ? new Etiqueta("SEM VOTOS VÁLIDOS", Tema.SUAVE, new Color(0xF1F5F9))
                : new Etiqueta(lider.getNome().toUpperCase(), Tema.PRIMARIA, Tema.PRIMARIA_CLARA).icone(Icone.Tipo.TROFEU);
        JPanel seloTopo = Ui.transparente(new BorderLayout());
        seloTopo.add(selo, BorderLayout.NORTH);
        cartao.add(Ui.extremos(cab, seloTopo));

        if (r.getLinhas().isEmpty()) {
            cartao.add(Ui.paragrafo("Nenhum candidato cadastrado para este cargo.", 14, Tema.SUAVE));
        }
        int posicao = 0;
        for (Apuracao.Linha l : r.getLinhas()) {
            posicao++;
            Avatar foto = new Avatar(42, 42, 12);
            foto.setCandidato(l.getCandidato());
            JPanel textos = Ui.transparente(new BorderLayout(0, 1));
            textos.add(Ui.rotulo("<html><b>" + PainelUrna.escapar(l.getNome()) + "</b>&nbsp;&nbsp;<span style='color:#64748B'>"
                    + l.getNumero() + "</span></html>", Tema.fonte(Font.PLAIN, 15), Tema.TINTA), BorderLayout.NORTH);
            textos.add(Ui.rotulo(l.getPartido(), Tema.fonte(Font.PLAIN, 12.5f), Tema.SUAVE), BorderLayout.CENTER);
            JLabel votos = Ui.rotulo("<html><div style='text-align:right'><b style='font-size:15px'>" + l.getVotos()
                    + "</b><br><span style='color:#64748B'>" + String.format("%.1f%%", l.getPercentual()) + "</span></div></html>",
                    Tema.fonte(Font.PLAIN, 12.5f), Tema.TINTA);
            votos.setHorizontalAlignment(SwingConstants.RIGHT);

            JPanel topo = Ui.transparente(new BorderLayout(12, 0));
            topo.add(foto, BorderLayout.WEST);
            topo.add(textos, BorderLayout.CENTER);
            topo.add(votos, BorderLayout.EAST);

            Color cor = posicao == 1 && l.getVotos() > 0 ? Tema.PRIMARIA : new Color(0x7C93BF);
            BarraVotos barra = barras.computeIfAbsent(cargo.name() + l.getNumero(), k -> new BarraVotos(cor, 8));
            barra.setCor(cor);
            barra.setValor(l.getPercentual() / 100.0);

            JPanel item = Ui.coluna(8);
            item.add(topo);
            item.add(barra);
            cartao.add(item);
        }

        JPanel rodape = Ui.transparente(new GridLayout(1, 3, 10, 0));
        rodape.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createMatteBorder(1, 0, 0, 0, Tema.BORDA),
                javax.swing.BorderFactory.createEmptyBorder(14, 0, 0, 0)));
        rodape.add(total("Válidos", r.getValidos(), Tema.SUCESSO));
        rodape.add(total("Brancos", r.getBrancos(), new Color(0x64748B)));
        rodape.add(total("Nulos", r.getNulos(), Tema.ALERTA));
        cartao.add(rodape);
        return cartao;
    }

    private static JComponent total(String rotulo, long valor, Color cor) {
        JPanel p = Ui.transparente(new BorderLayout());
        p.add(Ui.rotulo(String.valueOf(valor), Tema.titulo(22), cor), BorderLayout.CENTER);
        p.add(Ui.rotulo(rotulo.toUpperCase(), Tema.sobrelinha(10), Tema.SUAVE), BorderLayout.SOUTH);
        return p;
    }

    /** Salva a apuração em CSV (abre no Excel) — útil para o relatório final. */
    private void exportarCsv() {
        JFileChooser escolha = new JFileChooser();
        escolha.setSelectedFile(new File("apuracao_urna_cidada_"
                + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmm")) + ".csv"));
        if (escolha.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        Apuracao a = repositorio.getApuracao();
        try (PrintWriter out = new PrintWriter(escolha.getSelectedFile(), StandardCharsets.UTF_8)) {
            out.print('﻿'); // BOM para o Excel reconhecer acentos
            out.println("Cargo;Número;Candidato;Partido;Votos;% dos válidos");
            for (Cargo cargo : Cargo.values()) {
                Apuracao.Resultado r = a.getResultado(cargo);
                for (Apuracao.Linha l : r.getLinhas()) {
                    out.printf("%s;%s;%s;%s;%d;%.1f%n", cargo.getNome(), l.getNumero(), l.getNome(), l.getPartido(), l.getVotos(), l.getPercentual());
                }
                out.printf("%s;;BRANCOS;;%d;%n", cargo.getNome(), r.getBrancos());
                out.printf("%s;;NULOS;;%d;%n", cargo.getNome(), r.getNulos());
            }
            out.printf("TOTAL;;Eleitores;;%d;%n", a.getSessoes());
            JOptionPane.showMessageDialog(this, "Arquivo salvo em:\n" + escolha.getSelectedFile().getAbsolutePath(),
                    "Exportar CSV", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Não foi possível salvar: " + ex.getMessage(), "Exportar CSV", JOptionPane.ERROR_MESSAGE);
        }
    }
}
