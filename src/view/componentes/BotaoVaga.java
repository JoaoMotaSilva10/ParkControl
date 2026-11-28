package view.componentes;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.JButton;

import model.Movimentacao;
import model.Vaga;

/** Vaga clicável da planta. A situação aparece em texto, desenho e cor. */
public class BotaoVaga extends JButton {

    private static final long serialVersionUID = 1L;

    private final transient Vaga vaga;
    private final transient Movimentacao ocupacao;
    private boolean selecionada;

    public BotaoVaga(Vaga vaga, Movimentacao ocupacao) {
        this.vaga = vaga;
        this.ocupacao = ocupacao;
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setPreferredSize(new Dimension(80, 86));
        setMinimumSize(new Dimension(70, 80));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setToolTipText(montarDica());
        getAccessibleContext().setAccessibleName("Vaga " + montarDica());
    }

    public Vaga getVaga() {
        return vaga;
    }

    public void setSelecionada(boolean selecionada) {
        this.selecionada = selecionada;
        repaint();
    }

    private String montarDica() {
        String dica = vaga.getCodigo() + " - " + vaga.getStatus().getDescricao();
        return ocupacao == null ? dica : dica + " - " + ocupacao.getPlaca() + " (" + ocupacao.getNomeCliente() + ")";
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        desenharFundo(g2);
        Color corTexto = vaga.estaLivre() ? Tema.VERDE_TEXTO : Tema.VERMELHO_TEXTO;
        g2.setColor(corTexto);
        g2.setFont(Tema.negrito(15));
        escreverCentralizado(g2, vaga.getCodigo(), 24);
        if (ocupacao == null) {
            g2.setFont(Tema.negrito(28));
            escreverCentralizado(g2, "P", getHeight() / 2 + 14);
        } else {
            desenharCarro(g2, getWidth() / 2 - 24, getHeight() / 2 - 20);
            g2.setColor(corTexto);
            g2.setFont(Tema.fonte(12));
            escreverCentralizado(g2, ocupacao.getPlaca(), getHeight() - 26);
        }
        g2.setFont(Tema.negrito(11));
        escreverCentralizado(g2, vaga.estaLivre() ? "LIVRE" : "OCUPADA", getHeight() - 10);
        g2.dispose();
    }

    private void desenharFundo(Graphics2D g2) {
        g2.setColor(vaga.estaLivre() ? Tema.VERDE : Tema.VERMELHO);
        g2.fillRoundRect(3, 3, getWidth() - 7, getHeight() - 7, 10, 10);
        if (selecionada) {
            g2.setColor(Tema.AZUL_FORTE);
            g2.setStroke(new BasicStroke(4f));
        } else {
            g2.setColor(isFocusOwner() || getModel().isRollover() ? Tema.AZUL_FORTE : Tema.BORDA);
            g2.setStroke(new BasicStroke(1.5f));
        }
        g2.drawRoundRect(3, 3, getWidth() - 7, getHeight() - 7, 10, 10);
    }

    private void desenharCarro(Graphics2D g2, int x, int y) {
        g2.setStroke(new BasicStroke(1f));
        g2.setColor(new Color(0xB4655F));
        g2.fillRoundRect(x + 9, y, 30, 18, 12, 12);
        g2.fillRoundRect(x, y + 11, 48, 16, 10, 10);
        g2.setColor(Tema.SUPERFICIE);
        g2.fillRoundRect(x + 13, y + 4, 10, 8, 4, 4);
        g2.fillRoundRect(x + 26, y + 4, 9, 8, 4, 4);
        g2.setColor(Tema.TEXTO);
        g2.fillOval(x + 6, y + 21, 11, 11);
        g2.fillOval(x + 31, y + 21, 11, 11);
    }

    private void escreverCentralizado(Graphics2D g2, String texto, int y) {
        FontMetrics medidas = g2.getFontMetrics();
        g2.drawString(texto, (getWidth() - medidas.stringWidth(texto)) / 2, y);
    }
}
