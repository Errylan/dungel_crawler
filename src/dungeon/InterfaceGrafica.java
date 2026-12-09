package dungeon;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;

// Classe responsável por organizar e exibir toda a interface gráfica do jogo.
public class InterfaceGrafica {
    // A janela principal guarda os componentes Swing exibidos ao usuário.
    private final JFrame janela;
    // O CardLayout permite alternar entre o menu, a partida e outras telas.
    private final CardLayout cards;
    // O painel conteúdo recebe todas as telas do jogo para troca-las entre si.
    private final JPanel conteudo;
    // Campos usados pelo jogador para informar seu nome e escolher a dificuldade.
    private final JTextField campoNome;
    private final JComboBox<Dificuldade> dificuldade;

    // Objetos da partida atual, criados toda vez que um novo jogo começa.
    private Labirinto labirinto;
    private Jogador jogador;
    private PainelLabirinto painelLabirinto;
    private JLabel estatisticas;
    private Timer cronometro;
    private long inicioPartida;
    private long tempoPausado;
    private long inicioPausa;
    private int movimentos;
    private String nomeJogador;
    private final GerenciadorPontuacao gerenciador = new GerenciadorPontuacao();

    // Construtor responsável por preparar a janela e mostrar o menu inicial.
    public InterfaceGrafica() {
        janela = new JFrame("Dungeon Crawler");
        janela.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        janela.setMinimumSize(new Dimension(760, 680));

        cards = new CardLayout();
        conteudo = new JPanel(cards);

        campoNome = new JTextField(16);
        dificuldade = new JComboBox<>(Dificuldade.values());

        conteudo.add(criarTelaInicial(), "menu");
        janela.setContentPane(conteudo);
        janela.setLocationRelativeTo(null);
        janela.setVisible(true);
    }

    // Método público interno que monta o menu principal com nome e dificuldade.
    private JPanel criarTelaInicial() {
        // O GridBagLayout organiza o formulário em linhas e colunas.
        JPanel painel = new JPanel(new GridBagLayout());
        painel.setBackground(new Color(24, 28, 31));

        JPanel formulario = new JPanel(new GridBagLayout());
        formulario.setBorder(BorderFactory.createEmptyBorder(28, 32, 28, 32));
        formulario.setBackground(new Color(38, 43, 47));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(8, 8, 8, 8);
        c.gridx = 0;
        c.gridy = 0;
        c.gridwidth = 2;

        JLabel titulo = new JLabel("Dungeon Crawler");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 30));
        titulo.setForeground(new Color(238, 190, 92));
        formulario.add(titulo, c);

        c.gridy++;
        c.gridwidth = 1;
        JLabel labelNome = new JLabel("Nome:");
        labelNome.setForeground(Color.WHITE);
        formulario.add(labelNome, c);

        c.gridx = 1;
        campoNome.setText("Jogador");
        formulario.add(campoNome, c);

        c.gridx = 0;
        c.gridy++;
        JLabel labelDificuldade = new JLabel("Dificuldade:");
        labelDificuldade.setForeground(Color.WHITE);
        formulario.add(labelDificuldade, c);

        c.gridx = 1;
        formulario.add(dificuldade, c);

        c.gridx = 0;
        c.gridy++;
        c.gridwidth = 2;
        c.fill = GridBagConstraints.HORIZONTAL;

        JButton novoJogo = new JButton("Novo jogo");
        novoJogo.addActionListener(event -> iniciarJogo());
        formulario.add(novoJogo, c);

        c.gridy++;
        JButton tutorial = new JButton("Tutorial");
        tutorial.addActionListener(event -> mostrarTutorial());
        formulario.add(tutorial, c);

        c.gridy++;
        JButton pontuacoes = new JButton("Pontuações");
        pontuacoes.addActionListener(event -> mostrarPontuacoes());
        formulario.add(pontuacoes, c);

        painel.add(formulario);
        return painel;
    }

    // Cria os objetos da partida com base no nome e na dificuldade escolhidos.
    private void iniciarJogo() {
        // Se o campo estiver vazio, a partida usa um nome padrão para o jogador.
        nomeJogador = campoNome.getText().trim();
        if (nomeJogador.isEmpty()) {
            nomeJogador = "Jogador";
        }

        Dificuldade dificuldadeEscolhida = (Dificuldade) dificuldade.getSelectedItem();
        labirinto = new Labirinto(dificuldadeEscolhida.getLargura(), dificuldadeEscolhida.getAltura());
        labirinto.gerarLabirinto();
        labirinto.removerParedesExtras(dificuldadeEscolhida.getChanceRemoverParede());
        jogador = new Jogador();
        movimentos = 0;
        tempoPausado = 0;

        JPanel telaJogo = criarTelaJogo();
        conteudo.add(telaJogo, "jogo");
        cards.show(conteudo, "jogo");

        inicioPartida = System.currentTimeMillis();
        cronometro = new Timer(250, event -> atualizarEstatisticas());
        cronometro.start();
        telaJogo.requestFocusInWindow();
    }

    // Monta a tela da partida com estatísticas, labirinto e controles.
    private JPanel criarTelaJogo() {
        // BorderLayout separa o topo, o centro e o rodapé da tela da partida.
        JPanel painel = new JPanel(new BorderLayout(10, 10));
        painel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        painel.setBackground(new Color(24, 28, 31));

        estatisticas = new JLabel();
        estatisticas.setForeground(Color.WHITE);
        estatisticas.setFont(new Font("Monospaced", Font.BOLD, 16));
        painel.add(estatisticas, BorderLayout.NORTH);

        painelLabirinto = new PainelLabirinto(labirinto, jogador);
        painel.add(painelLabirinto, BorderLayout.CENTER);

        JPanel controles = new JPanel(new BorderLayout(8, 8));
        controles.setOpaque(false);

        JLabel orientacao = new JLabel("WASD ou setas para mover | P para pausar");
        orientacao.setForeground(new Color(205, 210, 214));
        controles.add(orientacao, BorderLayout.WEST);

        JButton pausar = new JButton("Pausar");
        pausar.addActionListener(event -> mostrarPausa());
        controles.add(pausar, BorderLayout.EAST);
        painel.add(controles, BorderLayout.SOUTH);

        configurarTeclas(painel);
        atualizarEstatisticas();
        return painel;
    }

    // Associa as teclas do teclado aos movimentos e à pausa da partida.
    private void configurarTeclas(JComponent painel) {
        // InputMap recebe as teclas e ActionMap recebe as ações executadas por elas.
        InputMap input = painel.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT);
        ActionMap actions = painel.getActionMap();

        adicionarComando(input, actions, "W", "CIMA_W", 'W');
        adicionarComando(input, actions, "UP", "CIMA_SETAS", 'W');
        adicionarComando(input, actions, "S", "BAIXO_W", 'S');
        adicionarComando(input, actions, "DOWN", "BAIXO_SETAS", 'S');
        adicionarComando(input, actions, "A", "ESQUERDA_W", 'A');
        adicionarComando(input, actions, "LEFT", "ESQUERDA_SETAS", 'A');
        adicionarComando(input, actions, "D", "DIREITA_W", 'D');
        adicionarComando(input, actions, "RIGHT", "DIREITA_SETAS", 'D');

        input.put(KeyStroke.getKeyStroke('P'), "PAUSAR");
        actions.put("PAUSAR", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent event) {
                mostrarPausa();
            }
        });
    }

    private void adicionarComando(InputMap input, ActionMap actions, String tecla,
                                 String nome, char direcao) {
        input.put(KeyStroke.getKeyStroke(tecla), nome);
        actions.put(nome, new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent event) {
                mover(direcao);
            }
        });
    }

    // Solicita o movimento ao jogador e verifica se ele chegou à saída.
    private void mover(char direcao) {
        if (jogador.tentarMover(direcao, labirinto)) {
            movimentos++;
            painelLabirinto.repaint();
            atualizarEstatisticas();

            if (labirinto.ehSaida(jogador.getPosicaoAtual())) {
                finalizarPartida();
            }
        }
    }

    // Atualiza as informações mostradas durante a partida.
    private void atualizarEstatisticas() {
        if (estatisticas == null) {
            return;
        }
        long tempoSegundos = obterTempoSegundos();
        estatisticas.setText("Jogador: " + nomeJogador
                + "    Movimentos: " + movimentos
                + "    Tempo: " + tempoSegundos + " s");
    }

    // Calcula o tempo ativo, excluindo os períodos em que o jogo estava pausado.
    private long obterTempoSegundos() {
        return (System.currentTimeMillis() - inicioPartida - tempoPausado) / 1000;
    }

    // Para o cronômetro, calcula a pontuação e mostra o resultado final.
    private void finalizarPartida() {
        cronometro.stop();
        long tempo = obterTempoSegundos();
        long pontuacao = Math.max(0, 1000 - movimentos * 10L - tempo);
        Pontuacao registro = new Pontuacao(nomeJogador,
                dificuldade.getSelectedItem().toString(), movimentos, tempo, pontuacao);
        try {
            gerenciador.salvar(registro);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(janela,
                    "Erro ao salvar a pontuação: " + e.getMessage(),
                    "Erro", JOptionPane.ERROR_MESSAGE);
        }
        JOptionPane.showMessageDialog(janela,
                "Parabens, " + nomeJogador + "!\n"
                        + "Movimentos: " + movimentos + "\n"
                        + "Tempo: " + tempo + " segundos\n"
                        + "Pontuacao: " + pontuacao,
                "Labirinto concluido",
                JOptionPane.INFORMATION_MESSAGE);
        cards.show(conteudo, "menu");
    }

    // Interrompe temporariamente o cronômetro e oferece opções ao jogador.
    private void mostrarPausa() {
        if (jogador == null || cronometro == null || !cronometro.isRunning()) {
            return;
        }

        cronometro.stop();
        inicioPausa = System.currentTimeMillis();

        Object[] opcoes = {"Continuar", "Tutorial", "Sair da partida"};
        int escolha = JOptionPane.showOptionDialog(janela,
                "Jogo pausado", "Pausa", JOptionPane.DEFAULT_OPTION,
                JOptionPane.INFORMATION_MESSAGE, null, opcoes, opcoes[0]);

        if (escolha == 1) {
            mostrarTutorial();
        } else if (escolha == 2) {
            tempoPausado += System.currentTimeMillis() - inicioPausa;
            cards.show(conteudo, "menu");
            return;
        }

        tempoPausado += System.currentTimeMillis() - inicioPausa;
        cronometro.start();
    }

    // Exibe uma janela explicando os movimentos e os sinais do labirinto.
    private void mostrarTutorial() {
        JOptionPane.showMessageDialog(janela,
                "Use W, A, S e D ou as setas para mover.\n"
                        + "Verde: inicio.\n"
                        + "Vermelho: saida.\n"
                        + "Use P ou o botao Pausar para abrir o menu de pausa.",
                "Tutorial", JOptionPane.INFORMATION_MESSAGE);
    }

    private void mostrarPontuacoes() {
        try {
            JTextArea area = new JTextArea(gerenciador.lerPontuacoes(), 12, 45);
            area.setEditable(false);
            JOptionPane.showMessageDialog(janela, new JScrollPane(area),
                    "Histórico de pontuações", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(janela,
                    "Erro ao carregar as pontuações: " + e.getMessage(),
                    "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Classe interna responsável por desenhar o mapa e o jogador na tela.
    private static class PainelLabirinto extends JPanel {
        // Guarda o labirinto e o jogador que serão usados durante a pintura.
        private final Labirinto labirinto;
        private final Jogador jogador;

        PainelLabirinto(Labirinto labirinto, Jogador jogador) {
            this.labirinto = labirinto;
            this.jogador = jogador;
            setBackground(new Color(20, 24, 27));
            setPreferredSize(new Dimension(650, 520));
        }

        // Método chamado pelo Swing sempre que o painel precisa ser redesenhado.
        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics;
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // Descobre o tamanho necessário para que o mapa caiba no painel.
            int linhas = labirinto.getAlturaMapa();
            int colunas = labirinto.getLarguraMapa();
            int tamanho = Math.max(4, Math.min(
                    (getWidth() - 20) / colunas,
                    (getHeight() - 20) / linhas));
            int origemX = (getWidth() - colunas * tamanho) / 2;
            int origemY = (getHeight() - linhas * tamanho) / 2;

            // Percorre todas as células da matriz e escolhe sua cor no painel.
            for (int linha = 0; linha < linhas; linha++) {
                for (int coluna = 0; coluna < colunas; coluna++) {
                    int x = origemX + coluna * tamanho;
                    int y = origemY + linha * tamanho;
                    int valor = labirinto.getValorCelula(linha, coluna);

                    if (valor == 0) {
                        g.setColor(new Color(66, 73, 78));
                    } else if (valor == 2) {
                        g.setColor(new Color(190, 68, 68));
                    } else if (valor == 3) {
                        g.setColor(new Color(76, 166, 112));
                    } else {
                        g.setColor(new Color(226, 220, 202));
                    }
                    g.fillRect(x, y, tamanho, tamanho);
                }
            }

            // Converte a posição lógica do jogador para a posição visual da matriz.
            Posicao posicao = jogador.getPosicaoAtual();
            int colunaMapa = posicao.getColuna() * 2 + 1;
            int linhaMapa = posicao.getLinha() * 2 + 1;
            int jogadorX = origemX + colunaMapa * tamanho + tamanho / 2;
            int jogadorY = origemY + linhaMapa * tamanho + tamanho / 2;
            g.setColor(new Color(238, 190, 92));
            int diametro = tamanho;
            g.fillOval(jogadorX - diametro / 2, jogadorY - diametro / 2, diametro, diametro);
            g.setColor(new Color(45, 38, 24));
            g.fillOval(jogadorX - diametro / 6, jogadorY - diametro / 6,
                    Math.max(2, diametro / 3), Math.max(2, diametro / 3));
        }
    }
}
