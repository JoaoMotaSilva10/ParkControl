package view.componentes;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.BorderFactory;
import javax.swing.JLabel;

/** Cartão com um título e um valor em destaque. A faixa colorida à esquerda indica o tipo de informação. */
public class CartaoIndicador extends PainelCartao {

    private static final long serialVersionUID = 1L;

    private final JLabel lblValor = Tema.titulo("-", 24);

    public CartaoIndicador(String titulo, Color corDestaque) {
        super(new BorderLayout(0, 4));
        setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Tema.BORDA),
                BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 6, 0, 0, corDestaque),
                        BorderFactory.createEmptyBorder(13, 14, 13, 12))));
        add(Tema.rotulo(titulo), BorderLayout.NORTH);
        add(lblValor, BorderLayout.CENTER);
    }

    public void setValor(Object valor) {
        lblValor.setText(String.valueOf(valor));
    }

    /** Torna o cartão um atalho para outra tela. */
    public void aoClicar(String dica, Runnable acao) {
        setToolTipText(dica);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                acao.run();
            }
        });
    }
}