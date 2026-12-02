package view.componentes;

import java.awt.Color;
import java.awt.Cursor;

import javax.swing.BorderFactory;
import javax.swing.JButton;

/** Botão com as cores do sistema. */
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
        setBackground(estilo.fundo);
        // Sem o preenchimento padrão do sistema, o botão mostra a cor de fundo definida acima.
        setContentAreaFilled(false);
        setOpaque(true);
        setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Tema.BORDA),
                BorderFactory.createEmptyBorder(7, 13, 7, 13)));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    @Override
    public void setEnabled(boolean habilitado) {
        super.setEnabled(habilitado);
        if (habilitado) {
            setBackground(estilo.fundo);
        } else {
            setBackground(Tema.CINZA);
        }
    }
}