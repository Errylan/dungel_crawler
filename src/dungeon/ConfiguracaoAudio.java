package dungeon;
import java.nio.file.*;
import java.io.*;
import java.util.Properties;

public class ConfiguracaoAudio {
    private final Path arquivo = Path.of("configuracoes.properties");
    private final Properties dados = new Properties();
    public ConfiguracaoAudio() {
        if (Files.exists(arquivo)) {
            try (InputStream in = Files.newInputStream(arquivo)) { dados.load(in); }
            catch (IOException | IllegalArgumentException e) { System.err.println("Configuração: " + e.getMessage()); }
        }
    }
    public boolean musicas() { return Boolean.parseBoolean(dados.getProperty("musicas", "true")); }
    public boolean efeitos() { return Boolean.parseBoolean(dados.getProperty("efeitos", "true")); }
    public void salvar(boolean musicas, boolean efeitos) {
        dados.setProperty("musicas", Boolean.toString(musicas));
        dados.setProperty("efeitos", Boolean.toString(efeitos));
        try (OutputStream out = Files.newOutputStream(arquivo)) { dados.store(out, "Dungeon Crawler - Audio"); }
        catch (IOException e) { System.err.println("Configuração: " + e.getMessage()); }
    }
}
