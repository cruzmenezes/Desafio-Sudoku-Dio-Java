import javax.swing.*;
import java.awt.*;

public class SudokuSwing extends JFrame {
    private JTextField[][] campos = new JTextField[9][9];
    private int[][] tabuleiro = new int[9][9];
    private boolean[][] fixo = new boolean[9][9];

    private final int[][] puzzleExemplo = {
            {5,3,0, 0,7,0, 0,0,0},
            {6,0,0, 1,9,5, 0,0,0},
            {0,9,8, 0,0,0, 0,6,0},

            {8,0,0, 0,6,0, 0,0,3},
            {4,0,0, 8,0,3, 0,0,1},
            {7,0,0, 0,2,0, 0,0,6},

            {0,6,0, 0,0,0, 2,8,0},
            {0,0,0, 4,1,9, 0,0,5},
            {0,0,0, 0,8,0, 0,7,9}
    };

    public SudokuSwing() {
        setTitle("Sudoku em Java (Swing)");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        JPanel painelGrade = new JPanel(new GridLayout(9, 9));

        // Criar campos
        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                JTextField campo = new JTextField();
                campo.setHorizontalAlignment(JTextField.CENTER);
                campo.setFont(new Font("SansSerif", Font.BOLD, 18));

                // Borda mais grossa nos blocos 3x3
                int top = (i % 3 == 0) ? 2 : 1;
                int left = (j % 3 == 0) ? 2 : 1;
                int bottom = (i == 8) ? 2 : 1;
                int right = (j == 8) ? 2 : 1;
                campo.setBorder(BorderFactory.createMatteBorder(top, left, bottom, right, Color.BLACK));

                campos[i][j] = campo;
                painelGrade.add(campo);
            }
        }

        add(painelGrade, BorderLayout.CENTER);

        // Painel de botões
        JPanel painelBotoes = new JPanel();

        JButton btnResolver = new JButton("Resolver");
        btnResolver.addActionListener(e -> {
            lerTabuleiro();
            if (resolver()) {
                atualizarCampos();
                JOptionPane.showMessageDialog(this, "Resolvido com sucesso!");
            } else {
                JOptionPane.showMessageDialog(this, "Sem solução encontrada.");
            }
        });

        JButton btnLimpar = new JButton("Limpar");
        btnLimpar.addActionListener(e -> {
            for (int i = 0; i < 9; i++) {
                for (int j = 0; j < 9; j++) {
                    if (!fixo[i][j]) {
                        campos[i][j].setText("");
                        tabuleiro[i][j] = 0;
                    }
                }
            }
        });

        painelBotoes.add(btnResolver);
        painelBotoes.add(btnLimpar);

        add(painelBotoes, BorderLayout.SOUTH);

        carregarPuzzle(puzzleExemplo);
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void carregarPuzzle(int[][] puzzle) {
        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                int val = puzzle[i][j];
                tabuleiro[i][j] = val;
                if (val != 0) {
                    campos[i][j].setText(String.valueOf(val));
                    campos[i][j].setEditable(false);
                    campos[i][j].setForeground(Color.BLUE);
                    fixo[i][j] = true;
                } else {
                    campos[i][j].setText("");
                    campos[i][j].setEditable(true);
                    fixo[i][j] = false;
                }
            }
        }
    }

    private void lerTabuleiro() {
        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                if (fixo[i][j]) continue;
                String txt = campos[i][j].getText().trim();
                if (txt.matches("[1-9]")) {
                    tabuleiro[i][j] = Integer.parseInt(txt);
                } else {
                    tabuleiro[i][j] = 0;
                }
            }
        }
    }

    private void atualizarCampos() {
        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                if (!fixo[i][j]) {
                    campos[i][j].setText(String.valueOf(tabuleiro[i][j]));
                }
            }
        }
    }

    private boolean movimentoValido(int linha, int coluna, int valor) {
        for (int k = 0; k < 9; k++) {
            if (tabuleiro[linha][k] == valor) return false;
            if (tabuleiro[k][coluna] == valor) return false;
        }
        int bi = (linha / 3) * 3;
        int bj = (coluna / 3) * 3;
        for (int i = bi; i < bi + 3; i++) {
            for (int j = bj; j < bj + 3; j++) {
                if (tabuleiro[i][j] == valor) return false;
            }
        }
        return true;
    }

    private boolean resolver() {
        int[] vazio = encontrarVazio();
        if (vazio == null) return true;
        int i = vazio[0];
        int j = vazio[1];
        for (int val = 1; val <= 9; val++) {
            if (movimentoValido(i, j, val)) {
                tabuleiro[i][j] = val;
                if (resolver()) return true;
                tabuleiro[i][j] = 0;
            }
        }
        return false;
    }

    private int[] encontrarVazio() {
        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                if (tabuleiro[i][j] == 0) return new int[]{i, j};
            }
        }
        return null;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(SudokuSwing::new);
    }
}
