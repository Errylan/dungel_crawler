package dungeon;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.NoSuchFileException;
import java.nio.file.StandardOpenOption;

public class GerenciadorPontuacao {
    private static final Path ARQUIVO = Path.of("pontuacoes.txt");

    public void salvar(Pontuacao pontuacao) throws IOException {
        try (BufferedWriter escritor = Files.newBufferedWriter(ARQUIVO,
                StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND)) {
            escritor.write(pontuacao.toString());
            escritor.newLine();
        }
    }

    public String lerPontuacoes() throws IOException {
        StringBuilder resultado = new StringBuilder();
        try (BufferedReader leitor = Files.newBufferedReader(ARQUIVO, StandardCharsets.UTF_8)) {
            String linha;
            while ((linha = leitor.readLine()) != null) {
                resultado.append(linha).append("\n");
            }
        } catch (NoSuchFileException e) {
            return "Nenhuma pontuação registrada.";
        }
        return resultado.length() == 0 ? "Nenhuma pontuação registrada." : resultado.toString();
    }
}
