package view;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.EventQueue;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;

import exception.ArquivoDadosException;
import exception.ParkControlException;
import model.Colaborador;
import service.Sistema;
import service.ValidacaoService;
import util.Formatador;
import view.componentes.BotaoPadrao;
import view.componentes.Estrutura;
import view.componentes.Formulario;
import view.componentes.Mensagens;
import view.componentes.PainelCartao;
import view.componentes.Tabela;
import view.componentes.Tela;
import view.componentes.Tema;

/** Cadastro de colaboradores. */
public class EmployeesWindow {

    private JFrame frame;
    private JTextField txtPesquisa;
    private Tabela tabela;
    private JTextField txtNome;
    private JTextField txtCpf;
    private JTextField txtTelefone;
    private JTextField txtFuncao;
    private BotaoPadrao btnCadastrar;
    private BotaoPadrao btnEditar;
    private BotaoPadrao btnExcluir;

    /** CPF do colaborador selecionado, ou null quando é um novo cadastro. */
    private String cpfSelecionado;

    /**
     * Launch the application.
     */
    public static void main(String[] args) {
        EventQueue.invokeLater(new Runnable() {
            public void run() {
                try {
                    if (!Sistema.autenticacao().estaAutenticado()) {
                        LoginWindow.main(args);
                        return;
                    }
                    EmployeesWindow window = new EmployeesWindow();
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
    public EmployeesWindow() {
        initialize();
        limpar();
    }

    /**
     * Initialize the contents of the frame.
     */
    private void initialize() {
        frame = new JFrame();
        JPanel conteudo = Estrutura.montar(frame, Tela.COLABORADORES, "Equipe do estacionamento");
        conteudo.add(criarPainelConsulta(), BorderLayout.CENTER);
        conteudo.add(criarPainelFormulario(), BorderLayout.EAST);
    }

    private JPanel criarPainelConsulta() {
        PainelCartao painel = new PainelCartao(new BorderLayout(0, 10));
        JPanel busca = new JPanel(new BorderLayout(8, 4));
        busca.setOpaque(false);
        txtPesquisa = Tema.campo(20);
        txtPesquisa.addActionListener(e -> pesquisar());
        BotaoPadrao btnPesquisar = new BotaoPadrao("Pesquisar", BotaoPadrao.Estilo.PRIMARIO);
        btnPesquisar.addActionListener(e -> pesquisar());
        busca.add(Tema.rotulo("Pesquisar por nome ou CPF"), BorderLayout.NORTH);
        busca.add(txtPesquisa, BorderLayout.CENTER);
        busca.add(btnPesquisar, BorderLayout.EAST);
        painel.add(busca, BorderLayout.NORTH);

        tabela = new Tabela("Nome", "CPF", "Telefone", "Função");
        tabela.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tabela.getSelectedRow() >= 0) {
                mostrar(cpfDaLinha(tabela.getSelectedRow()));
            }
        });
        JScrollPane rolagem = new JScrollPane(tabela);
        rolagem.setBorder(BorderFactory.createLineBorder(Tema.BORDA));
        painel.add(rolagem, BorderLayout.CENTER);
        return painel;
    }

    private JPanel criarPainelFormulario() {
        PainelCartao painel = new PainelCartao(new BorderLayout());
        painel.setPreferredSize(new Dimension(310, 0));
        Formulario formulario = new Formulario();
        formulario.adicionarLinha(Tema.titulo("Dados do colaborador", 15));
        txtNome = Tema.campo(18);
        txtCpf = Tema.campo(18);
        txtTelefone = Tema.campo(18);
        txtFuncao = Tema.campo(18);
        formulario.adicionarCampo("Nome *", txtNome);
        formulario.adicionarCampo("CPF *", txtCpf);
        formulario.adicionarCampo("Telefone *", txtTelefone);
        formulario.adicionarCampo("Função *", txtFuncao);

        btnCadastrar = new BotaoPadrao("Cadastrar", BotaoPadrao.Estilo.SUCESSO);
        btnEditar = new BotaoPadrao("Salvar edição", BotaoPadrao.Estilo.PRIMARIO);
        btnExcluir = new BotaoPadrao("Excluir", BotaoPadrao.Estilo.PERIGO);
        BotaoPadrao btnLimpar = new BotaoPadrao("Limpar", BotaoPadrao.Estilo.NEUTRO);
        btnCadastrar.addActionListener(e -> salvar(true));
        btnEditar.addActionListener(e -> salvar(false));
        btnExcluir.addActionListener(e -> excluir());
        btnLimpar.addActionListener(e -> limpar());

        JPanel botoes = new JPanel(new GridLayout(2, 2, 8, 8));
        botoes.setOpaque(false);
        botoes.add(btnCadastrar);
        botoes.add(btnEditar);
        botoes.add(btnLimpar);
        botoes.add(btnExcluir);
        formulario.adicionarLinha(botoes);
        formulario.finalizar();
        painel.add(formulario, BorderLayout.CENTER);
        return painel;
    }

    private void pesquisar() {
        tabela.limpar();
        for (Colaborador c : Sistema.colaboradores().pesquisarColaboradores(txtPesquisa.getText())) {
            tabela.adicionar(c.getNome(), Formatador.cpf(c.getCpf()), Formatador.telefone(c.getTelefone()),
                    c.getFuncao());
        }
    }

    private String cpfDaLinha(int linha) {
        return ValidacaoService.somenteNumeros(tabela.getValueAt(linha, 1).toString());
    }

    private void mostrar(String cpf) {
        Colaborador colaborador = Sistema.colaboradores().buscarColaborador(cpf);
        cpfSelecionado = cpf;
        txtNome.setText(colaborador.getNome());
        txtCpf.setText(Formatador.cpf(colaborador.getCpf()));
        txtTelefone.setText(Formatador.telefone(colaborador.getTelefone()));
        txtFuncao.setText(colaborador.getFuncao());
        atualizarBotoes();
    }

    private void limpar() {
        cpfSelecionado = null;
        txtPesquisa.setText("");
        txtNome.setText("");
        txtCpf.setText("");
        txtTelefone.setText("");
        txtFuncao.setText("");
        pesquisar();
        atualizarBotoes();
    }

    private void atualizarBotoes() {
        boolean existente = cpfSelecionado != null;
        txtCpf.setEditable(!existente);
        btnCadastrar.setEnabled(!existente);
        btnEditar.setEnabled(existente);
        btnExcluir.setEnabled(existente);
    }

    private void salvar(boolean cadastroNovo) {
        Colaborador dados = new Colaborador(txtNome.getText(), txtCpf.getText(), txtTelefone.getText(),
                txtFuncao.getText());
        try {
            if (cadastroNovo) {
                Sistema.colaboradores().cadastrarColaborador(dados);
            } else {
                Sistema.colaboradores().atualizarColaborador(dados);
            }
            limpar();
            Mensagens.sucesso(frame, cadastroNovo ? "Colaborador cadastrado." : "Colaborador atualizado.");
        } catch (ArquivoDadosException e) {
            Mensagens.erro(frame, e.getMessage());
        } catch (ParkControlException e) {
            Mensagens.aviso(frame, e.getMessage());
        }
    }

    private void excluir() {
        if (!Mensagens.confirmar(frame, "Excluir o colaborador selecionado?")) {
            return;
        }
        try {
            Sistema.colaboradores().excluirColaborador(cpfSelecionado);
            limpar();
            Mensagens.sucesso(frame, "Colaborador excluído.");
        } catch (ArquivoDadosException e) {
            Mensagens.erro(frame, e.getMessage());
        } catch (ParkControlException e) {
            Mensagens.aviso(frame, e.getMessage());
        }
    }

    public JFrame getFrame() {
        return frame;
    }
}
