package br.edu.ifba.rotaverse.config;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

/** Configuração do banco */
public final class Config {

    private static final Properties ARQUIVO = carregarArquivo();

    private Config() { }

    private static Properties carregarArquivo() {
        Properties p = new Properties();
        try (InputStream in = Config.class.getResourceAsStream("/application.properties")) {
            if (in != null) {
                p.load(new InputStreamReader(in, StandardCharsets.UTF_8));
            }
        } catch (Exception e) {
            System.err.println("[config] Não foi possível ler application.properties: " + e.getMessage());
        }
        return p;
    }

    public static String valor(String chave, String padrao) {
        String env = System.getenv(envDe(chave));
        if (env != null && !env.isBlank()) return env.trim();
        String sys = System.getProperty(chave);
        if (sys != null && !sys.isBlank()) return sys.trim();
        String arq = ARQUIVO.getProperty(chave);
        if (arq != null && !arq.isBlank()) return arq.trim();
        return padrao;
    }

    private static String envDe(String chave) {
        return "ROTAVERDE_" + chave.toUpperCase().replace('.', '_');
    }

    public static String dbUrl() { return valor("db.url", ""); }

    public static String dbUser() { return valor("db.user", ""); }

    public static String dbPassword() { return valor("db.password", ""); }

    public static boolean temBancoConfigurado() {
        String url = dbUrl();
        return url != null && !url.isBlank() && !url.startsWith("jdbc:h2");
    }
}
