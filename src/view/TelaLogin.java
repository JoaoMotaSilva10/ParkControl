package view;

import java.awt.BorderLayout;
import java.awt.EventQueue;
import java.awt.GridBagLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

import excecao.ExcecaoDadosInvalidos;
import servico.Sistema;
import view.componentes.BotaoPadrao;
import view.componentes.Formulario;
import view.componentes.PainelCartao;
import view.componentes.Tema;

/** Tela de login. É a janela inicial do sistema. */
public class TelaLogin {

    private JFrame janela;
    private JTextField txtUsuario;
    private JPasswordField txtSenha;
    private JLabel lblMensagem;

    /**
     * Inicia a aplicação.
     */
    public static void main(String[] args) {
        EventQueue.invokeLater(new Runnable() {
            public void run() {
                try {
                    Tema.aplicar();
                    // Os dados ficam só em memória: são criados uma vez, ao abrir o programa.
                    Sistema.iniciar();
                    TelaLogin tela = new TelaLogin();
                    tela.janela.setVisible(true);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
    }

    /**
     * Cria a aplicação.
     */
    public TelaLogin() {
        inicializar();
    }

    /**
     * Monta o conteúdo da janela.
     */
    private void inicializar() {
        janela = new JFrame();
        janela.setTitle("ParkControl - Login");
        janela.setSize(520, 520);
        janela.setResizable(false);
        janela.setLocationRelativeTo(null);
        janela.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel fundo = new JPanel(new GridBagLayout());
        fundo.setBackground(Tema.FUNDO);
        janela.setContentPane(fundo);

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
        btnEntrar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                entrar();
            }
        });
        formulario.adicionarLinha(btnEntrar);
        janela.getRootPane().setDefaultButton(btnEntrar);
    }

    private void entrar() {
        try {
            if (!Sistema.autenticacao().autenticar(txtUsuario.getText(), new String(txtSenha.getPassword()))) {
                lblMensagem.setText("Usuário ou senha incorretos.");
                txtSenha.setText("");
                txtSenha.requestFocusInWindow();
                return;
            }
        } catch (ExcecaoDadosInvalidos e) {
            lblMensagem.setText(e.getMessage());
            return;
        }
        lblMensagem.setText(" ");
        TelaPrincipal principal = new TelaPrincipal();
        principal.getJanela().setVisible(true);
        janela.dispose();
    }

    public JFrame getJanela() {
        return janela;
    }
}
