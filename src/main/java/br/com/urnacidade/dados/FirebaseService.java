package br.com.urnacidade.dados;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.cloud.firestore.Firestore;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.cloud.FirestoreClient;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;

/**
 * Responsável apenas por abrir a conexão com o Firebase.
 * Procura a credencial, nesta ordem:
 *  1. variável de ambiente GOOGLE_APPLICATION_CREDENTIALS;
 *  2. primeiro arquivo .json dentro da pasta "credenciais" ao lado do projeto.
 * A pasta credenciais/ já está no .gitignore, então a chave não vai para o GitHub.
 */
public final class FirebaseService {

    private static Firestore db;
    private static String caminhoCredencial;

    private FirebaseService() { }

    public static synchronized Firestore conectar() throws IOException {
        if (db != null) return db;

        File credencial = localizarCredencial();
        caminhoCredencial = credencial.getAbsolutePath();

        try (FileInputStream arquivo = new FileInputStream(credencial)) {
            if (FirebaseApp.getApps().isEmpty()) {
                FirebaseOptions options = FirebaseOptions.builder()
                        .setCredentials(GoogleCredentials.fromStream(arquivo))
                        .build();
                FirebaseApp.initializeApp(options);
            }
        }
        db = FirestoreClient.getFirestore();
        return db;
    }

    private static File localizarCredencial() throws IOException {
        String variavel = System.getenv("GOOGLE_APPLICATION_CREDENTIALS");
        if (variavel != null && !variavel.isBlank()) {
            File f = new File(variavel.trim().replace("\"", ""));
            if (f.isFile()) return f;
            throw new IOException("A variável GOOGLE_APPLICATION_CREDENTIALS aponta para um arquivo que não existe:\n" + f);
        }
        File pasta = br.com.urnacidade.Pastas.localizar("credenciais");
        File[] jsons = pasta.listFiles((d, nome) -> nome.toLowerCase().endsWith(".json"));
        if (jsons != null && jsons.length > 0) return jsons[0];

        throw new IOException("Credencial do Firebase não encontrada.\n"
                + "Configure GOOGLE_APPLICATION_CREDENTIALS ou coloque o arquivo .json\n"
                + "da conta de serviço na pasta: " + pasta.getAbsolutePath());
    }

    public static Firestore getDb() {
        if (db == null) throw new IllegalStateException("Firebase ainda não foi conectado.");
        return db;
    }

    public static String getCaminhoCredencial() { return caminhoCredencial; }

    /** Id do projeto no Firebase, para exibir na tela. */
    public static String getIdProjeto() {
        try {
            String id = getDb().getOptions().getProjectId();
            return id == null ? "" : id;
        } catch (Throwable t) {
            return "";
        }
    }
}
