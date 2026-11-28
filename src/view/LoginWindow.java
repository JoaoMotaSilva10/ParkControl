package view;

import java.awt.BorderLayout;
import java.awt.EventQueue;
import java.awt.GridBagLayout;
import java.nio.file.Path;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

import exception.ArquivoDadosException;
import exception.DadosInvalidosException;
import service.Sistema;
import view.componentes.BotaoPadrao;
import view.componentes.Formulario;
import view.componentes.Mensagens;
import view.componentes.PainelCartao;
import view.componentes.Tema;

/** Tela de login. É a janela inicial do sistema. */
public class LoginWindow {

    private JFrame frame;
    private JTextField txtUsuario;
    private JPasswordField txtSenha;
    private JLabel lblMensagem;

    /**
     * Launch the application.
     */
    public static void main(String[] args) {
        EventQueue.invokeLater(new Runnable() {
            public void run() {
                try {
                    Tema.aplicar();
                    LoginWindow window = new LoginWindow();
                    window.frame.setVisible(true);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
    }

    /**
     * Create the application.
     */
    public LoginWindow() {
        initialize();
    }

    /**
     * Initialize the contents of the frame.
     */
    private void initialize() {
        frame = new JFrame();
        frame.setTitle("ParkControl - Login");
        frame.setSize(520, 520);
        frame.setResizable(false);
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel fundo = new JPanel(new GridBagLayout());
        fundo.setBackground(Tema.FUNDO);
        frame.setContentPane(fundo);

        PainelCartao cartao = new PainelCartao(new BorderLayout());
        cartao.setBorder(Tema.margem(32));
        fundo.add(cartao);

        Formulario formulario = new Formulario();
        cartao.add(formulario, BorderLayout.CENTER);

        JLabel lblMarca = Tema.titulo("ParkControl", 28);
        lblMarca.setForeground(Tema.AZUL_FORTE);
        formulario.adicionarLinha(lblMarca);
        formulario.adicionarLinha(Tema.rotulo("Gestão de Estacionamento"));

        txtUsuario = Tema.campo(22);
        formulario.adicionarCampo("Usuário", txtUsuario);

        txtSenha = new JPasswordField(22);
        formulario.adicionarCampo("Senha", txtSenha);

        lblMensagem = new JLabel(" ");
        lblMensagem.setForeground(Tema.VERMELHO_TEXTO);
        formulario.adicionarLinha(lblMensagem);

        BotaoPadrao btnEntrar = new BotaoPadrao("Entrar", BotaoPadrao.Estilo.PRIMARIO);
        btnEntrar.addActionListener(e -> entrar());
        formulario.adicionarLinha(btnEntrar);
        frame.getRootPane().setDefaultButton(btnEntrar);
    }

    private void entrar() {
        try {
            if (!Sistema.autenticacao().autenticar(txtUsuario.getText(), new String(txtSenha.getPassword()))) {
                lblMensagem.setText("Usuário ou senha incorretos.");
                txtSenha.setText("");
                txtSenha.requestFocusInWindow();
                return;
            }
        } catch (DadosInvalidosException e) {
            lblMensagem.setText(e.getMessage());
            return;
        }
        lblMensagem.setText(" ");
        if (carregarDados()) {
            MainWindow principal = new MainWindow();
            principal.getFrame().setVisible(true);
            frame.dispose();
        } else {
            Sistema.autenticacao().sair();
        }
    }

    private boolean carregarDados() {
        try {
            Sistema.iniciar();
            if (!Sistema.getAvisos().isEmpty()) {
                Mensagens.aviso(frame, String.join("\n", Sistema.getAvisos()));
            }
            return true;
        } catch (ArquivoDadosException e) {
            return recriarDados(e.getMessage());
        }
    }

    private boolean recriarDados(String motivo) {
        if (!Mensagens.confirmar(frame, motivo + "\n\nDeseja guardar uma cópia dos arquivos atuais"
                + "\ne recriar os dados de demonstração?")) {
            return false;
        }
        try {
            Path backup = Sistema.iniciarComDadosNovos();
            Mensagens.sucesso(frame, "Dados recriados. A cópia foi guardada em " + backup + ".");
            return true;
        } catch (ArquivoDadosException e) {
            Mensagens.erro(frame, e.getMessage());
            return false;
        }
    }

    public JFrame getFrame() {
        return frame;
    }
}
