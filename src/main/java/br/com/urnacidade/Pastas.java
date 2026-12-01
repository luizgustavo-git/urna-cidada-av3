package br.com.urnacidade;

import java.io.File;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Encontra as pastas do projeto (fotos, sons, credenciais) mesmo quando o
 * programa é aberto de outro lugar: pasta atual, uma pasta abaixo (zip extraído
 * dentro de outra pasta), ou a pasta onde está o .jar / target/classes.
 */
public final class Pastas {

    private Pastas() { }

    public static File localizar(String nome) {
        for (File base : bases()) {
            File direta = new File(base, nome);
            if (direta.isDirectory() && temArquivos(direta)) return direta;
            File[] filhos = base.listFiles(File::isDirectory);
            if (filhos != null) {
                for (File filho : filhos) {
                    File f = new File(filho, nome);
                    if (f.isDirectory() && temArquivos(f)) return f;
                }
            }
        }
        return new File(nome);   // padrão: pasta atual (pode não existir)
    }

    private static boolean temArquivos(File pasta) {
        File[] arquivos = pasta.listFiles(f -> f.isFile() && !f.getName().equalsIgnoreCase("LEIA-ME.txt"));
        return arquivos != null && arquivos.length > 0;
    }

    private static Set<File> bases() {
        Set<File> bases = new LinkedHashSet<>();
        bases.add(new File("").getAbsoluteFile());
        try {
            File origem = new File(Pastas.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            // .../projeto/target/UrnaCidada.jar  ou  .../projeto/target/classes
            for (File f = origem; f != null && bases.size() < 6; f = f.getParentFile()) bases.add(f);
        } catch (Exception ignorado) { }
        return bases;
    }
}
