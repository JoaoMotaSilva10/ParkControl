package view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JTextArea;

import modelo.Recibo;
import modelo.Ticket;
import view.componentes.BotaoPadrao;
import view.componentes.Tema;

/** Mostra o ticket de entrada ou o recibo de saída. */
public class DialogoComprovante extends JDialog {

    private static final long serialVersionUID = 1L;

    private final String texto;

    public DialogoComprovante(JFrame pai, Ticket ticket) {
        super(pai, "Ticket de entrada", true);
        this.texto = ticket.gerarTexto();
        inicializar();
    }

    public DialogoComprovante(JFrame pai, Recibo recibo) {
        super(pai, "Recibo de saída", true);
        this.texto = recibo.gerarTexto();
        inicializar();
    }

    private void inicializar() {
        JPanel painel = new JPanel(new BorderLayout(0, 12));
        painel.setBackground(Tema.SUPERFICIE);
        painel.setBorder(Tema.margem(20));
        setContentPane(painel);

        JTextArea txtComprovante = new JTextArea(texto);
        txtComprovante.setEditable(false);
        txtComprovante.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        txtComprovante.setForeground(Tema.TEXTO);
        txtComprovante.setBackground(Tema.FUNDO);
        txtComprovante.setBorder(Tema.margem(12));
        painel.add(txtComprovante, BorderLayout.CENTER);

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        botoes.setOpaque(false);
        BotaoPadrao btnFechar = new BotaoPadrao("Fechar", BotaoPadrao.Estilo.NEUTRO);
        btnFechar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });
        botoes.add(btnFechar);
        painel.add(botoes, BorderLayout.SOUTH);

        pack();
        setResizable(false);
        setLocationRelativeTo(getOwner());
    }
}
