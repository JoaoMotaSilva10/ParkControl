package view.componentes;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JTextField;
import javax.swing.UIManager;
import javax.swing.border.Border;

/** Cores, fontes e estilos usados em todas as telas. */
public final class Tema {

    public static final Color FUNDO = new Color(0xF4F6F9);
    public static final Color SUPERFICIE = Color.WHITE;
    public static final Color BORDA = new Color(0xD9DFE7);
    public static final Color TEXTO = new Color(0x1F2933);
    public static final Color TEXTO_SUAVE = new Color(0x5B6775);
    public static final Color AZUL = new Color(0xBFE3F7);
    public static final Color AZUL_FORTE = new Color(0x1B7DB5);
    public static final Color AZUL_TEXTO = new Color(0x0B4A6F);
    public static final Color VERDE = new Color(0xCBEFD3);
    public static final Color VERDE_TEXTO = new Color(0x14532D);
    public static final Color VERMELHO = new Color(0xFADCD9);
    public static final Color VERMELHO_TEXTO = new Color(0x8B1E1E);
    public static final Color CINZA = new Color(0xE1E5EB);

    private static final String FAMILIA = "Segoe UI";

    private Tema() {
    }

    /** Aplica a aparência do sistema operacional e os textos em português. */
    public static void aplicar() {
        Locale.setDefault(Locale.forLanguageTag("pt-BR"));
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // Sem a aparência do sistema, o Swing usa a aparência padrão.
        }
        for (String chave : new String[] { "Label.font", "TextField.font", "PasswordField.font", "ComboBox.font",
                "Table.font", "TabbedPane.font", "OptionPane.messageFont", "OptionPane.buttonFont",
                "ToolTip.font" }) {
            UIManager.put(chave, fonte(13));
        }
        UIManager.put("OptionPane.yesButtonText", "Sim");
        UIManager.put("OptionPane.noButtonText", "Não");
        UIManager.put("OptionPane.cancelButtonText", "Cancelar");
        UIManager.put("OptionPane.okButtonText", "OK");
    }

    public static Font fonte(int tamanho) {
        return new Font(FAMILIA, Font.PLAIN, tamanho);
    }

    public static Font negrito(int tamanho) {
        return new Font(FAMILIA, Font.BOLD, tamanho);
    }

    public static JLabel titulo(String texto, int tamanho) {
        JLabel rotulo = new JLabel(texto);
        rotulo.setFont(negrito(tamanho));
        rotulo.setForeground(TEXTO);
        rotulo.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 12));
        return rotulo;
    }

    public static JLabel rotulo(String texto) {
        JLabel rotulo = new JLabel(texto);
        rotulo.setFont(fonte(13));
        rotulo.setForeground(TEXTO_SUAVE);
        rotulo.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 12));
        return rotulo;
    }

    public static JTextField campo(int colunas) {
        JTextField campo = new JTextField(colunas);
        ajustarAltura(campo);
        return campo;
    }

    public static void ajustarAltura(JComponent componente) {
        Dimension tamanho = componente.getPreferredSize();
        componente.setPreferredSize(new Dimension(tamanho.width, 32));
        componente.setMinimumSize(new Dimension(60, 32));
    }

    public static Border margem(int tamanho) {
        return BorderFactory.createEmptyBorder(tamanho, tamanho, tamanho, tamanho);
    }
}
