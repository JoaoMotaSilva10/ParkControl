package view.componentes;

import java.awt.Component;

import javax.swing.JOptionPane;

/** Diálogos padronizados. */
public final class Mensagens {

    private static final String TITULO = "ParkControl";

    private Mensagens() {
    }

    public static void sucesso(Component pai, String texto) {
        JOptionPane.showMessageDialog(pai, texto, TITULO, JOptionPane.INFORMATION_MESSAGE);
    }

    public static void aviso(Component pai, String texto) {
        JOptionPane.showMessageDialog(pai, texto, TITULO, JOptionPane.WARNING_MESSAGE);
    }

    public static void erro(Component pai, String texto) {
        JOptionPane.showMessageDialog(pai, texto, TITULO, JOptionPane.ERROR_MESSAGE);
    }

    public static boolean confirmar(Component pai, String texto) {
        return JOptionPane.showConfirmDialog(pai, texto, TITULO, JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }
}
