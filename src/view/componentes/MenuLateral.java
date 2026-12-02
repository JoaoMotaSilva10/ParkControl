package view.componentes;

import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import view.Navegador;

/** Menu de navegação presente em todas as janelas após o login. */
public class MenuLateral extends JPanel {

    private static final long serialVersionUID = 1L;

    public MenuLateral(JFrame frame, Tela atual) {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(Tema.SUPERFICIE);
        setPreferredSize(new Dimension(200, 0));
        setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, Tema.BORDA),
                BorderFactory.createEmptyBorder(20, 14, 18, 14)));

        JLabel marca = Tema.titulo("ParkControl", 20);
        marca.setForeground(Tema.AZUL_FORTE);
        adicionar(marca, 0);
        adicionar(Tema.rotulo("Gestão de Estacionamento"), 22);

        for (Tela tela : Tela.values()) {
            ItemMenu item = new ItemMenu(tela.getTitulo(), tela == atual);
            item.addActionListener(e -> {
                if (tela != atual) {
                    Navegador.abrir(frame, tela);
                }
            });
            adicionar(item, 4);
        }
        add(Box.createVerticalGlue());
        ItemMenu configuracoes = new ItemMenu("Configurações", false);
        configuracoes.addActionListener(e -> Navegador.abrirConfiguracoes(frame, atual));
        adicionar(configuracoes, 4);
        ItemMenu sair = new ItemMenu("Sair", false);
        sair.addActionListener(e -> Navegador.sair(frame));
        adicionar(sair, 0);
    }

    private void adicionar(JComponent componente, int espacoAbaixo) {
        componente.setAlignmentX(Component.LEFT_ALIGNMENT);
        add(componente);
        add(Box.createVerticalStrut(espacoAbaixo));
    }

    private static class ItemMenu extends JButton {
        private static final long serialVersionUID = 1L;

        private final boolean ativo;

        ItemMenu(String texto, boolean ativo) {
            super(texto);
            this.ativo = ativo;
            setHorizontalAlignment(SwingConstants.LEFT);
            setFont(ativo ? Tema.negrito(14) : Tema.fonte(14));
            setForeground(ativo ? Tema.AZUL_TEXTO : Tema.TEXTO);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setBorder(BorderFactory.createEmptyBorder(9, 12, 9, 12));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        @Override
        protected void paintComponent(Graphics g) {
            if (ativo || getModel().isRollover() || isFocusOwner()) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(ativo ? Tema.AZUL : Tema.FUNDO);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.dispose();
            }
            super.paintComponent(g);
        }
    }
}
