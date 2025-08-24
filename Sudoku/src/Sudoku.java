import java.util.*;

public class Sudoku {
    public static void main(String[] args) {
        new JogoSudoku().iniciar();
    }
}

class JogoSudoku {
    private int[][] tabuleiro = new int[9][9];
    private boolean[][] fixo = new boolean[9][9]; // marca as posições iniciais (não podem ser alteradas)
    private final Scanner sc = new Scanner(System.in);

    // Um tabuleiro inicial simples (0 = vazio)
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

    public void iniciar() {
        carregarPuzzle(puzzleExemplo);
        System.out.println("=== Sudoku (Console) ===");
        System.out.println("Comandos:");
        System.out.println("  jogar L C V   -> coloca valor V (1-9) na linha L e coluna C (1-9)");
        System.out.println("  apagar L C    -> apaga o valor na linha L e coluna C (se não for fixo)");
        System.out.println("  resolver      -> resolve automaticamente (backtracking)");
        System.out.println("  sair          -> encerra o jogo\n");

        loopJogo();
    }

    private void carregarPuzzle(int[][] origem) {
        for (int i = 0; i < 9; i++) {
            System.arraycopy(origem[i], 0, tabuleiro[i], 0, 9);
            for (int j = 0; j < 9; j++) {
                fixo[i][j] = tabuleiro[i][j] != 0; // célula inicial é fixa
            }
        }
    }

    private void loopJogo() {
        while (true) {
            imprimirTabuleiro();
            if (completo()) {
                System.out.println("Parabéns! Você completou o Sudoku! 🎉");
                break;
            }

            System.out.print("\nDigite um comando: ");
            String linha = sc.nextLine().trim().toLowerCase();

            if (linha.equals("sair")) {
                System.out.println("Até mais!");
                break;
            } else if (linha.equals("resolver")) {
                if (resolver()) {
                    System.out.println("Resolvido automaticamente.");
                } else {
                    System.out.println("Não foi possível resolver (sem solução).");
                }
                continue;
            } else if (linha.startsWith("jogar")) {
                // Formato: jogar L C V
                String[] p = linha.split("\\s+");
                if (p.length != 4) {
                    System.out.println("Uso: jogar L C V (ex.: jogar 1 3 9)");
                    continue;
                }
                try {
                    int L = Integer.parseInt(p[1]);
                    int C = Integer.parseInt(p[2]);
                    int V = Integer.parseInt(p[3]);
                    jogar(L, C, V);
                } catch (NumberFormatException e) {
                    System.out.println("Valores inválidos. Use números inteiros 1-9.");
                }
            } else if (linha.startsWith("apagar")) {
                // Formato: apagar L C
                String[] p = linha.split("\\s+");
                if (p.length != 3) {
                    System.out.println("Uso: apagar L C (ex.: apagar 1 3)");
                    continue;
                }
                try {
                    int L = Integer.parseInt(p[1]);
                    int C = Integer.parseInt(p[2]);
                    apagar(L, C);
                } catch (NumberFormatException e) {
                    System.out.println("Valores inválidos. Use números inteiros 1-9.");
                }
            } else {
                System.out.println("Comando não reconhecido.");
            }
        }
    }

    private void imprimirTabuleiro() {
        System.out.println();
        for (int i = 0; i < 9; i++) {
            if (i % 3 == 0 && i != 0) {
                System.out.println("------+-------+------");
            }
            for (int j = 0; j < 9; j++) {
                if (j % 3 == 0 && j != 0) System.out.print("| ");
                int v = tabuleiro[i][j];
                String s = (v == 0 ? "." : String.valueOf(v));
                // Negrito visual não existe no console padrão, então marcamos fixos com * opcional
                if (fixo[i][j] && v != 0) {
                    System.out.print(s + "* ");
                } else {
                    System.out.print(s + "  ");
                }
            }
            System.out.println();
        }
        System.out.println("\n(*) números com * são fixos (vieram do puzzle inicial).");
    }

    private void jogar(int L, int C, int V) {
        if (!dentro(1, L, 9) || !dentro(1, C, 9) || !dentro(1, V, 9)) {
            System.out.println("Valores fora do intervalo. Use L, C, V entre 1 e 9.");
            return;
        }
        int i = L - 1, j = C - 1;
        if (fixo[i][j]) {
            System.out.println("Posição fixa. Não pode alterar.");
            return;
        }
        if (!movimentoValido(i, j, V)) {
            System.out.println("Jogada inválida: quebra regra de linha/coluna/bloco.");
            return;
        }
        tabuleiro[i][j] = V;
    }

    private void apagar(int L, int C) {
        if (!dentro(1, L, 9) || !dentro(1, C, 9)) {
            System.out.println("Valores fora do intervalo. Use L e C entre 1 e 9.");
            return;
        }
        int i = L - 1, j = C - 1;
        if (fixo[i][j]) {
            System.out.println("Posição fixa. Não pode apagar.");
            return;
        }
        tabuleiro[i][j] = 0;
    }

    private boolean movimentoValido(int i, int j, int v) {
        // linha
        for (int c = 0; c < 9; c++) {
            if (tabuleiro[i][c] == v) return false;
        }
        // coluna
        for (int l = 0; l < 9; l++) {
            if (tabuleiro[l][j] == v) return false;
        }
        // bloco 3x3
        int bi = (i / 3) * 3;
        int bj = (j / 3) * 3;
        for (int l = 0; l < 3; l++) {
            for (int c = 0; c < 3; c++) {
                if (tabuleiro[bi + l][bj + c] == v) return false;
            }
        }
        return true;
    }

    private boolean completo() {
        for (int[] linha : tabuleiro) {
            for (int v : linha) {
                if (v == 0) return false;
            }
        }
        return true;
    }

    private boolean dentro(int min, int v, int max) {
        return v >= min && v <= max;
    }

    // ----- RESOLVEDOR (Backtracking) -----
    public boolean resolver() {
        int[] pos = encontrarVazio();
        if (pos == null) return true; // sem espaços vazios -> resolvido
        int i = pos[0], j = pos[1];

        for (int val = 1; val <= 9; val++) {
            if (movimentoValido(i, j, val)) {
                tabuleiro[i][j] = val;
                if (resolver()) return true;
                tabuleiro[i][j] = 0; // backtrack
            }
        }
        return false; // nenhum valor funcionou
    }

    private int[] encontrarVazio() {
        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                if (tabuleiro[i][j] == 0) return new int[]{i, j};
            }
        }
        return null;
    }
}
