package view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.nio.file.Path;

import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;

import exception.ArquivoDadosException;
import model.Recibo;
import model.Ticket;
import service.Sistema;
import view.componentes.Arquivos;
import view.componentes.BotaoPadrao;
import view.componentes.Mensagens;
import view.componentes.PainelQrCode;
import view.componentes.Tema;

/** Mostra o ticket de entrada ou o recibo de saída e permite salvar em TXT. */
public class ComprovanteDialog extends JDialog {

    private static final long serialVersionUID = 1L;

    private final String texto;
    private final String nomeArquivo;

    public ComprovanteDialog(JFrame pai, Ticket ticket) {
        super(pai, "Ticket de entrada", true);
        this.texto = ticket.gerarTexto();
        this.nomeArquivo = "ticket_" + ticket.getNumero() + ".txt";
        initialize(ticket.getNumero());
    }

    public ComprovanteDialog(JFrame pai, Recibo recibo) {
        super(pai, "Recibo de saída", true);
        this.texto = recibo.gerarTexto();
        this.nomeArquivo = "recibo_" + recibo.getMovimentacao().getNumeroTicket() + ".txt";
        initialize(null);
    }

    private void initialize(String numeroQrCode) {
        JPanel painel = new JPanel(new BorderLayout(0, 12));
        painel.setBackground(Tema.SUPERFICIE);
        painel.setBorder(Tema.margem(20));
        setContentPane(painel);

        if (numeroQrCode != null) {
            painel.add(criarPainelQrCode(numeroQrCode), BorderLayout.NORTH);
        }

        JTextArea txtComprovante = new JTextArea(texto);
        txtComprovante.setEditable(false);
        txtComprovante.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        txtComprovante.setForeground(Tema.TEXTO);
        txtComprovante.setBackground(Tema.FUNDO);
        txtComprovante.setBorder(Tema.margem(12));
        painel.add(txtComprovante, BorderLayout.CENTER);

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        botoes.setOpaque(false);
        BotaoPadrao btnSalvar = new BotaoPadrao("Salvar TXT", BotaoPadrao.Estilo.PRIMARIO);
        btnSalvar.addActionListener(e -> salvar());
        BotaoPadrao btnFechar = new BotaoPadrao("Fechar", BotaoPadrao.Estilo.NEUTRO);
        btnFechar.addActionListener(e -> dispose());
        botoes.add(btnSalvar);
        botoes.add(btnFechar);
        painel.add(botoes, BorderLayout.SOUTH);

        pack();
        setResizable(false);
        setLocationRelativeTo(getOwner());
    }

    private JPanel criarPainelQrCode(String numero) {
        JPanel centralizado = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        centralizado.setOpaque(false);
        centralizado.add(new PainelQrCode(numero));
        JPanel painel = new JPanel(new BorderLayout(0, 4));
        painel.setOpaque(false);
        painel.add(centralizado, BorderLayout.CENTER);
        JLabel lblAviso = Tema.rotulo("QR Code fictício - não escaneável");
        lblAviso.setHorizontalAlignment(SwingConstants.CENTER);
        painel.add(lblAviso, BorderLayout.SOUTH);
        return painel;
    }

    private void salvar() {
        Path destino = Arquivos.escolherDestino(this, nomeArquivo, "txt");
        if (destino == null) {
            return;
        }
        try {
            Sistema.relatorios().salvarTexto(destino, texto);
            Mensagens.sucesso(this, "Comprovante salvo com sucesso.");
        } catch (ArquivoDadosException e) {
            Mensagens.erro(this, e.getMessage());
        }
    }
}
