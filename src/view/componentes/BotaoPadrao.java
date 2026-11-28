package view.componentes;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.BorderFactory;
import javax.swing.JButton;

/** Botão plano com as cores do sistema. */
public class BotaoPadrao extends JButton {

    private static final long serialVersionUID = 1L;

    public enum Estilo {
        PRIMARIO(Tema.AZUL, Tema.AZUL_TEXTO),
        SUCESSO(Tema.VERDE, Tema.VERDE_TEXTO),
        PERIGO(Tema.VERMELHO, Tema.VERMELHO_TEXTO),
        NEUTRO(Tema.SUPERFICIE, Tema.TEXTO);

        private final Color fundo;
        private final Color texto;

        Estilo(Color fundo, Color texto) {
            this.fundo = fundo;
            this.texto = texto;
        }
    }

    private final Estilo estilo;

    public BotaoPadrao(String texto, Estilo estilo) {
        super(texto);
        this.estilo = estilo;
        setFont(Tema.negrito(13));
        setForeground(estilo.texto);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setRolloverEnabled(true);
        setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    @Override
    public void setEnabled(boolean habilitado) {
        super.setEnabled(habilitado);
        setForeground(habilitado ? estilo.texto : Tema.TEXTO_SUAVE);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(corDeFundo());
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
        g2.setColor(isFocusOwner() ? Tema.AZUL_FORTE : Tema.BORDA);
        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
        g2.dispose();
        super.paintComponent(g);
    }

    private Color corDeFundo() {
        if (!isEnabled()) {
            return Tema.CINZA;
        }
        if (getModel().isRollover() || getModel().isPressed()) {
            return new Color(Math.max(0, estilo.fundo.getRed() - 14), Math.max(0, estilo.fundo.getGreen() - 14),
                    Math.max(0, estilo.fundo.getBlue() - 14));
        }
        return estilo.fundo;
    }
}
