package dungeon;
import javax.sound.sampled.*;
import java.nio.file.*;
import java.io.IOException;

public class GerenciadorAudio {
    private Clip musica;
    private Clip vitoria;
    private final ConfiguracaoAudio config = new ConfiguracaoAudio();
    private final java.util.Set<Clip> ativos = java.util.concurrent.ConcurrentHashMap.newKeySet();
    private String faixa;
    private boolean pausado;
    public boolean musicasAtivas() { return config.musicas(); }
    public boolean efeitosAtivos() { return config.efeitos(); }
    public void configurar(boolean musicas, boolean efeitos) {
        config.salvar(musicas, efeitos);
        if (!musicas) fecharMusica();
        else if (musica == null && faixa != null && !pausado) tocarFaixa();
        if (!efeitos) {
            pararVitoria();
            for (Clip c : ativos) c.close();
            ativos.clear();
        }
    }
    private Clip abrir(Path caminho, float volume) {
        if (!Files.isRegularFile(caminho)) { System.err.println("Áudio não encontrado: " + caminho.toAbsolutePath()); return null; }
        Clip clip = null;
        try (AudioInputStream stream = AudioSystem.getAudioInputStream(caminho.toFile())) {
            clip = AudioSystem.getClip();
            clip.open(stream);
            if (clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
                FloatControl ganho = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
                ganho.setValue(Math.max(ganho.getMinimum(), Math.min(ganho.getMaximum(), volume)));
            }
            return clip;
        } catch (IOException | UnsupportedAudioFileException | LineUnavailableException | IllegalArgumentException e) {
            if (clip != null) clip.close();
            System.err.println("Audio: " + e.getMessage());
            return null;
        }
    }
    public void efeito(String nome) {
        if (!efeitosAtivos()) return;
        Clip c = abrir(Path.of("audios", "efeitos", nome + ".wav"), nome.equals("hover") ? -20f : -12f);
        if (c == null) return;
        ativos.add(c);
        c.addLineListener(e -> { if (e.getType() == LineEvent.Type.STOP || e.getType() == LineEvent.Type.CLOSE) { ativos.remove(c); if (c.isOpen()) c.close(); } });
        c.start();
    }
    public void musica(String nome) {
        pararMusica();
        faixa = nome; pausado = false;
        if (musicasAtivas()) tocarFaixa();
    }
    private void tocarFaixa() {
        String nome = faixa;
        Path p = Path.of("audios", "musicas", nome + ".wav");
        if (!Files.exists(p) && !nome.equals("menu")) p = Path.of("audios", "musicas", "partida.wav");
        musica = abrir(p, -18f);
        if (musica != null) musica.loop(Clip.LOOP_CONTINUOUSLY);
    }
    private void fecharMusica() { if (musica != null) { musica.close(); musica = null; } }
    public void pararMusica() { fecharMusica(); faixa = null; pausado = false; }
    public void pausar() { pausado = true; if (musica != null) musica.stop(); }
    public void continuar() { pausado = false; if (!musicasAtivas()) return; if (musica != null) musica.loop(Clip.LOOP_CONTINUOUSLY); else if (faixa != null) tocarFaixa(); }
    public void vitoria() { pararMusica(); pararVitoria(); if (!efeitosAtivos()) return; vitoria = abrir(Path.of("audios", "efeitos", "vitoria.wav"), -7f); if (vitoria != null) vitoria.start(); }
    public void pararVitoria() { if (vitoria != null) { vitoria.close(); vitoria = null; } }
}
