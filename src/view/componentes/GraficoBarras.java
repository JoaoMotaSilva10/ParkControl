package view.componentes;

import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JPanel;

/** Gráfico simples de barras verticais com o valor acima de cada barra. */
public class GraficoBarras extends JPanel {

    private static final long serialVersionUID = 1L;
    private static final int RODAPE = 22;
    private static final int TOPO = 22;

    private final List<String> rotulos = new ArrayList<>();
    private final List<Integer> valores = new ArrayList<>();

    public GraficoBarras() {
        setOpaque(false);
        setPreferredSize(new Dimension(320, 160));
    }

    public void limpar() {
        rotulos.clear();
        valores.clear();
    }

    public void adicionar(String rotulo, int valor) {
        rotulos.add(rotulo);
        valores.add(valor);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (valores.isEmpty()) {
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setFont(Tema.fonte(12));
        int maior = 1;
        for (int valor : valores) {
            maior = Math.max(maior, valor);
        }
        int base = getHeight() - RODAPE;
        int alturaUtil = Math.max(1, base - TOPO);
        int espaco = getWidth() / valores.size();
        int largura = Math.min(40, espaco * 6 / 10);
        for (int i = 0; i < valores.size(); i++) {
            int centro = espaco * i + espaco / 2;
            int altura = valores.get(i) * alturaUtil / maior;
            g2.setColor(Tema.AZUL_FORTE);
            g2.fillRoundRect(centro - largura / 2, base - altura, largura, altura, 6, 6);
            g2.setColor(Tema.TEXTO);
            escrever(g2, String.valueOf(valores.get(i)), centro, base - altura - 6);
            g2.setColor(Tema.TEXTO_SUAVE);
            escrever(g2, rotulos.get(i), centro, getHeight() - 5);
        }
        g2.setColor(Tema.BORDA);
        g2.drawLine(0, base, getWidth(), base);
        g2.dispose();
    }

    private void escrever(Graphics2D g2, String texto, int centro, int y) {
        FontMetrics medidas = g2.getFontMetrics();
        g2.drawString(texto, centro - medidas.stringWidth(texto) / 2, y);
    }
}
