package view.componentes;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.util.Random;

import javax.swing.JPanel;

/** Matriz ilustrativa parecida com um QR Code. Não é escaneável. */
public class PainelQrCode extends JPanel {

    private static final long serialVersionUID = 1L;
    private static final int LADO = 25;
    private static final int TAMANHO_MODULO = 6;
    private static final int MARGEM = 2;

    private final boolean[][] matriz = new boolean[LADO][LADO];

    public PainelQrCode(String identificador) {
        int total = (LADO + 2 * MARGEM) * TAMANHO_MODULO;
        setPreferredSize(new Dimension(total, total));
        setBackground(Color.WHITE);
        preencher(identificador);
        desenharMarcador(0, 0);
        desenharMarcador(0, LADO - 7);
        desenharMarcador(LADO - 7, 0);
    }

    /** O mesmo ticket sempre gera o mesmo desenho. */
    private void preencher(String identificador) {
        Random sorteio = new Random(identificador.hashCode());
        for (int linha = 0; linha < LADO; linha++) {
            for (int coluna = 0; coluna < LADO; coluna++) {
                matriz[linha][coluna] = sorteio.nextBoolean();
            }
        }
    }

    private void desenharMarcador(int linhaInicial, int colunaInicial) {
        for (int linha = -1; linha <= 7; linha++) {
            for (int coluna = -1; coluna <= 7; coluna++) {
                int l = linhaInicial + linha;
                int c = colunaInicial + coluna;
                if (l >= 0 && c >= 0 && l < LADO && c < LADO) {
                    int distancia = Math.max(Math.abs(linha - 3), Math.abs(coluna - 3));
                    matriz[l][c] = distancia == 3 || distancia <= 1;
                }
            }
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.setColor(Color.BLACK);
        for (int linha = 0; linha < LADO; linha++) {
            for (int coluna = 0; coluna < LADO; coluna++) {
                if (matriz[linha][coluna]) {
                    g.fillRect((coluna + MARGEM) * TAMANHO_MODULO, (linha + MARGEM) * TAMANHO_MODULO,
                            TAMANHO_MODULO, TAMANHO_MODULO);
                }
            }
        }
    }
}
