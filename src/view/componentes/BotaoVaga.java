package view.componentes;

import java.awt.Cursor;
import java.awt.Dimension;

import javax.swing.BorderFactory;
import javax.swing.JButton;

import modelo.Movimentacao;
import modelo.Vaga;

/** Vaga clicável da planta: verde quando livre (com "P"), vermelha quando ocupada (com a placa). */
public class BotaoVaga extends JButton {

    private static final long serialVersionUID = 1L;

    private final transient Vaga vaga;

    public BotaoVaga(Vaga vaga, Movimentacao ocupacao) {
        this.vaga = vaga;
        String meio;
        if (ocupacao == null) {
            meio = "P";
        } else {
            meio = ocupacao.getPlaca();
        }
        // O HTML permite escrever o texto do botão em três linhas centralizadas.
        setText("<html><center><b>" + vaga.getCodigo() + "</b><br>" + meio + "<br><small>"
                + vaga.getSituacao().getDescricao().toUpperCase() + "</small></center></html>");
        if (vaga.estaLivre()) {
            setBackground(Tema.VERDE);
            setForeground(Tema.VERDE_TEXTO);
        } else {
            setBackground(Tema.VERMELHO);
            setForeground(Tema.VERMELHO_TEXTO);
        }
        setFont(Tema.negrito(13));
        setContentAreaFilled(false);
        setOpaque(true);
        setPreferredSize(new Dimension(80, 86));
        setMinimumSize(new Dimension(70, 80));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setToolTipText(montarDica(ocupacao));
        getAccessibleContext().setAccessibleName("Vaga " + montarDica(ocupacao));
        setSelecionada(false);
    }

    public Vaga getVaga() {
        return vaga;
    }

    /** A vaga selecionada ganha um contorno azul mais grosso. */
    public void setSelecionada(boolean selecionada) {
        if (selecionada) {
            setBorder(BorderFactory.createLineBorder(Tema.AZUL_FORTE, 4));
        } else {
            setBorder(BorderFactory.createLineBorder(Tema.BORDA, 1));
        }
    }

    private String montarDica(Movimentacao ocupacao) {
        String dica = vaga.getCodigo() + " - " + vaga.getSituacao().getDescricao();
        if (ocupacao == null) {
            return dica;
        }
        return dica + " - " + ocupacao.getPlaca() + " (" + ocupacao.getNomeCliente() + ")";
    }
}