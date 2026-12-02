package view.componentes;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;

/** Painel com campos empilhados, cada um com o rótulo acima. */
public class Formulario extends JPanel {

    private static final long serialVersionUID = 1L;

    private int linha;

    public Formulario() {
        super(new GridBagLayout());
        setOpaque(false);
    }

    public void adicionarCampo(String rotulo, JComponent campo) {
        JLabel lbl = Tema.rotulo(rotulo);
        lbl.setLabelFor(campo);
        adicionar(lbl, 0, 2);
        Tema.ajustarAltura(campo);
        adicionar(campo, 0, 8);
    }

    public void adicionarLinha(JComponent componente) {
        adicionar(componente, 2, 8);
    }

    /** Empurra os campos para o topo. Deve ser chamado por último. */
    public void finalizar() {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = linha++;
        gbc.weighty = 1;
        add(new JLabel(), gbc);
    }

    private void adicionar(JComponent componente, int acima, int abaixo) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = linha++;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(acima, 0, abaixo, 0);
        add(componente, gbc);
    }
}
