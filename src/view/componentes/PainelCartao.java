package view.componentes;

import java.awt.LayoutManager;

import javax.swing.BorderFactory;
import javax.swing.JPanel;

/** Painel branco com contorno, usado para agrupar conteúdos. */
public class PainelCartao extends JPanel {

    private static final long serialVersionUID = 1L;

    public PainelCartao(LayoutManager layout) {
        super(layout);
        setBackground(Tema.SUPERFICIE);
        setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Tema.BORDA), Tema.margem(16)));
    }
}