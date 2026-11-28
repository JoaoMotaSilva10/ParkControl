package view.componentes;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.BorderFactory;
import javax.swing.JLabel;

/** Cartão com um título e um valor em destaque. */
public class CartaoIndicador extends PainelCartao {

    private static final long serialVersionUID = 1L;

    private final JLabel lblValor = Tema.titulo("-", 24);
    private final Color corDestaque;

    public CartaoIndicador(String titulo, Color corDestaque) {
        super(new BorderLayout(0, 4));
        this.corDestaque = corDestaque;
        setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 12));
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

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.setColor(corDestaque);
        g.fillRect(8, 16, 5, getHeight() - 32);
    }
}
