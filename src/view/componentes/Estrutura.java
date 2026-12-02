package view.componentes;

import java.awt.BorderLayout;
import java.awt.Dimension;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JPanel;

/** Estrutura comum das janelas: menu lateral, cabeçalho e área de conteúdo. */
public final class Estrutura {

    private Estrutura() {
    }

    /** Configura a janela e devolve o painel onde a tela coloca seu conteúdo. */
    public static JPanel montar(JFrame janela, ItemTela tela, String subtitulo) {
        janela.setTitle("ParkControl - " + tela.getTitulo());
        janela.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        janela.setSize(1240, 760);
        janela.setMinimumSize(new Dimension(1100, 680));
        janela.setLocationRelativeTo(null);

        JPanel cabecalho = new JPanel(new BorderLayout());
        cabecalho.setOpaque(false);
        cabecalho.add(Tema.titulo(tela.getTitulo(), 24), BorderLayout.NORTH);
        cabecalho.add(Tema.rotulo(subtitulo), BorderLayout.SOUTH);

        JPanel conteudo = new JPanel(new BorderLayout(16, 16));
        conteudo.setOpaque(false);

        JPanel principal = new JPanel(new BorderLayout(0, 16));
        principal.setBackground(Tema.FUNDO);
        principal.setBorder(BorderFactory.createEmptyBorder(18, 24, 20, 24));
        principal.add(cabecalho, BorderLayout.NORTH);
        principal.add(conteudo, BorderLayout.CENTER);

        JPanel raiz = new JPanel(new BorderLayout());
        raiz.add(new MenuLateral(janela, tela), BorderLayout.WEST);
        raiz.add(principal, BorderLayout.CENTER);
        janela.setContentPane(raiz);
        return conteudo;
    }
}
