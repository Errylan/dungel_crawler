package dungeon;

public class Pontuacao {
    private final String nome;
    private final String dificuldade;
    private final int movimentos;
    private final long tempo;
    private final long pontos;

    public Pontuacao(String nome, String dificuldade, int movimentos, long tempo, long pontos) {
        this.nome = nome;
        this.dificuldade = dificuldade;
        this.movimentos = movimentos;
        this.tempo = tempo;
        this.pontos = pontos;
    }

    @Override
    public String toString() {
        return nome + " | " + dificuldade + " | Movimentos: " + movimentos
                + " | Tempo: " + tempo + "s | Pontos: " + pontos;
    }
}

