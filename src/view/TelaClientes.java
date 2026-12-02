package view;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.EventQueue;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;

import excecao.ExcecaoParkControl;
import modelo.Cliente;
import modelo.Veiculo;
import servico.Sistema;
import servico.ServicoValidacao;
import util.Formatador;
import view.componentes.BotaoPadrao;
import view.componentes.Estrutura;
import view.componentes.Formulario;
import view.componentes.Mensagens;
import view.componentes.PainelCartao;
import view.componentes.Tabela;
import view.componentes.ItemTela;
import view.componentes.Tema;

/** Cadastro e consulta de clientes e de seus veículos. */
public class TelaClientes {

    private JFrame janela;
    private JTextField txtPesquisa;
    private Tabela tabelaClientes;
    private JTextField txtNome;
    private JTextField txtCpf;
    private JTextField txtTelefone;
    private JTextField txtEmail;
    private BotaoPadrao btnSalvar;
    private BotaoPadrao btnEditar;
    private BotaoPadrao btnExcluir;
    private Tabela tabelaVeiculos;
    private JTextField txtPlaca;
    private JTextField txtModelo;
    private JTextField txtCor;
    private BotaoPadrao btnSalvarVeiculo;
    private BotaoPadrao btnExcluirVeiculo;

    /** CPF do cliente selecionado, ou null quando o formulário é de um novo cadastro. */
    private String cpfSelecionado;

    /**
     * Inicia a aplicação.
     */
    public static void main(String[] args) {
        EventQueue.invokeLater(new Runnable() {
            public void run() {
                try {
                    if (!Sistema.autenticacao().estaAutenticado()) {
                        TelaLogin.main(args);
                        return;
                    }
                    TelaClientes tela = new TelaClientes();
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
    public TelaClientes() {
        inicializar();
        pesquisar();
        novo();
    }

    /**
     * Monta o conteúdo da janela.
     */
    private void inicializar() {
        janela = new JFrame();
        JPanel conteudo = Estrutura.montar(janela, ItemTela.CLIENTES, "Cadastro de clientes e de seus veículos");
        conteudo.add(criarPainelConsulta(), BorderLayout.CENTER);

        JPanel lateral = new JPanel(new BorderLayout(12, 0));
        lateral.setOpaque(false);
        lateral.add(criarPainelCliente(), BorderLayout.WEST);
        lateral.add(criarPainelVeiculos(), BorderLayout.CENTER);
        conteudo.add(lateral, BorderLayout.EAST);
    }

    private JPanel criarPainelConsulta() {
        PainelCartao painel = new PainelCartao(new BorderLayout(0, 10));
        Formulario busca = new Formulario();
        txtPesquisa = Tema.campo(20);
        txtPesquisa.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                pesquisar();
            }
        });
        busca.adicionarCampo("Pesquisar por nome ou CPF", txtPesquisa);
        BotaoPadrao btnPesquisar = new BotaoPadrao("Pesquisar", BotaoPadrao.Estilo.PRIMARIO);
        btnPesquisar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                pesquisar();
            }
        });
        busca.adicionarLinha(btnPesquisar);
        painel.add(busca, BorderLayout.NORTH);

        tabelaClientes = new Tabela("Nome", "CPF");
        tabelaClientes.larguras(105, 110);
        tabelaClientes.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting() && tabelaClientes.getSelectedRow() >= 0) {
                    mostrarCliente(cpfDaLinha(tabelaClientes.getSelectedRow()));
                }
            }
        });
        JScrollPane rolagem = new JScrollPane(tabelaClientes);
        rolagem.setBorder(BorderFactory.createLineBorder(Tema.BORDA));
        painel.add(rolagem, BorderLayout.CENTER);
        return painel;
    }

    private JPanel criarPainelCliente() {
        PainelCartao painel = new PainelCartao(new BorderLayout());
        painel.setPreferredSize(new Dimension(250, 0));
        Formulario formulario = new Formulario();
        formulario.adicionarLinha(Tema.titulo("Dados do cliente", 15));
        txtNome = Tema.campo(18);
        txtCpf = Tema.campo(18);
        txtTelefone = Tema.campo(18);
        txtEmail = Tema.campo(18);
        formulario.adicionarCampo("Nome *", txtNome);
        formulario.adicionarCampo("CPF *", txtCpf);
        formulario.adicionarCampo("Telefone *", txtTelefone);
        formulario.adicionarCampo("E-mail", txtEmail);

        BotaoPadrao btnNovo = new BotaoPadrao("Novo", BotaoPadrao.Estilo.PRIMARIO);
        btnSalvar = new BotaoPadrao("Salvar", BotaoPadrao.Estilo.SUCESSO);
        btnEditar = new BotaoPadrao("Editar", BotaoPadrao.Estilo.NEUTRO);
        btnExcluir = new BotaoPadrao("Excluir", BotaoPadrao.Estilo.PERIGO);
        BotaoPadrao btnLimpar = new BotaoPadrao("Limpar", BotaoPadrao.Estilo.NEUTRO);
        btnNovo.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                novo();
            }
        });
        btnSalvar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                salvarCliente();
            }
        });
        btnEditar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                editar();
            }
        });
        btnExcluir.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                excluirCliente();
            }
        });
        btnLimpar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                limpar();
            }
        });
        formulario.adicionarLinha(criarBotoes(btnNovo, btnEditar));
        formulario.adicionarLinha(btnSalvar);
        formulario.adicionarLinha(criarBotoes(btnLimpar, btnExcluir));
        formulario.finalizar();
        painel.add(formulario, BorderLayout.CENTER);
        return painel;
    }

    private JPanel criarPainelVeiculos() {
        PainelCartao painel = new PainelCartao(new BorderLayout(0, 10));
        painel.setPreferredSize(new Dimension(240, 0));
        painel.add(Tema.titulo("Veículos do cliente", 15), BorderLayout.NORTH);

        tabelaVeiculos = new Tabela("Placa", "Modelo", "Cor");
        tabelaVeiculos.larguras(90, 70, 50);
        tabelaVeiculos.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting()) {
                    mostrarVeiculo();
                }
            }
        });
        JScrollPane rolagem = new JScrollPane(tabelaVeiculos);
        rolagem.setBorder(BorderFactory.createLineBorder(Tema.BORDA));
        painel.add(rolagem, BorderLayout.CENTER);

        Formulario formulario = new Formulario();
        txtPlaca = Tema.campo(12);
        txtModelo = Tema.campo(12);
        txtCor = Tema.campo(12);
        formulario.adicionarCampo("Placa *", txtPlaca);
        formulario.adicionarCampo("Modelo *", txtModelo);
        formulario.adicionarCampo("Cor *", txtCor);
        btnSalvarVeiculo = new BotaoPadrao("Salvar veículo", BotaoPadrao.Estilo.SUCESSO);
        btnExcluirVeiculo = new BotaoPadrao("Excluir veículo", BotaoPadrao.Estilo.PERIGO);
        btnSalvarVeiculo.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                salvarVeiculo();
            }
        });
        btnExcluirVeiculo.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                excluirVeiculo();
            }
        });
        formulario.adicionarLinha(btnSalvarVeiculo);
        formulario.adicionarLinha(btnExcluirVeiculo);
        painel.add(formulario, BorderLayout.SOUTH);
        return painel;
    }

    private JPanel criarBotoes(BotaoPadrao... botoes) {
        JPanel painel = new JPanel(new GridLayout(1, botoes.length, 8, 0));
        painel.setOpaque(false);
        for (BotaoPadrao botao : botoes) {
            painel.add(botao);
        }
        return painel;
    }

    // --------------------------------------------------------------- clientes

    private void pesquisar() {
        tabelaClientes.limpar();
        for (Cliente cliente : Sistema.clientes().pesquisarClientes(txtPesquisa.getText())) {
            tabelaClientes.adicionar(cliente.getNome(), Formatador.cpf(cliente.getCpf()));
        }
    }

    private String cpfDaLinha(int linha) {
        return ServicoValidacao.somenteNumeros(tabelaClientes.getValueAt(linha, 1).toString());
    }

    private void novo() {
        cpfSelecionado = null;
        tabelaClientes.clearSelection();
        limparCamposCliente();
        habilitarEdicao(true);
        txtNome.requestFocusInWindow();
    }

    /** Limpa a pesquisa e o formulário. */
    private void limpar() {
        txtPesquisa.setText("");
        pesquisar();
        novo();
    }

    private void limparCamposCliente() {
        txtNome.setText("");
        txtCpf.setText("");
        txtTelefone.setText("");
        txtEmail.setText("");
        carregarVeiculos();
    }

    private void mostrarCliente(String cpf) {
        Cliente cliente = Sistema.clientes().buscarCliente(cpf);
        cpfSelecionado = cpf;
        txtNome.setText(cliente.getNome());
        txtCpf.setText(Formatador.cpf(cliente.getCpf()));
        txtTelefone.setText(Formatador.telefone(cliente.getTelefone()));
        txtEmail.setText(cliente.getEmail());
        habilitarEdicao(false);
        carregarVeiculos();
    }

    private void editar() {
        habilitarEdicao(true);
        txtNome.requestFocusInWindow();
    }

    /** O CPF identifica o cadastro e só pode ser digitado em um cliente novo. */
    private void habilitarEdicao(boolean editavel) {
        boolean existente = cpfSelecionado != null;
        txtNome.setEditable(editavel);
        txtCpf.setEditable(editavel && !existente);
        txtTelefone.setEditable(editavel);
        txtEmail.setEditable(editavel);
        btnSalvar.setEnabled(editavel);
        btnEditar.setEnabled(existente && !editavel);
        btnExcluir.setEnabled(existente);
    }

    private void salvarCliente() {
        Cliente dados = new Cliente(txtNome.getText(), txtCpf.getText(), txtTelefone.getText(), txtEmail.getText());
        try {
            boolean cadastroNovo = cpfSelecionado == null;
            Cliente salvo = cadastroNovo ? Sistema.clientes().cadastrarCliente(dados)
                    : Sistema.clientes().atualizarCliente(dados);
            txtPesquisa.setText("");
            pesquisar();
            selecionarLinha(salvo.getCpf());
            Mensagens.sucesso(janela, cadastroNovo ? "Cliente cadastrado." : "Cliente atualizado.");
        } catch (ExcecaoParkControl e) {
            Mensagens.aviso(janela, e.getMessage());
        }
    }

    private void selecionarLinha(String cpf) {
        for (int linha = 0; linha < tabelaClientes.getRowCount(); linha++) {
            if (cpfDaLinha(linha).equals(cpf)) {
                tabelaClientes.setRowSelectionInterval(linha, linha);
                tabelaClientes.scrollRectToVisible(tabelaClientes.getCellRect(linha, 0, true));
            }
        }
    }

    private void excluirCliente() {
        if (!Mensagens.confirmar(janela, "Excluir o cliente e os veículos vinculados a ele?")) {
            return;
        }
        try {
            Sistema.clientes().excluirCliente(cpfSelecionado);
            pesquisar();
            novo();
            Mensagens.sucesso(janela, "Cliente excluído.");
        } catch (ExcecaoParkControl e) {
            Mensagens.aviso(janela, e.getMessage());
        }
    }

    // --------------------------------------------------------------- veículos

    private void carregarVeiculos() {
        tabelaVeiculos.limpar();
        txtPlaca.setText("");
        txtModelo.setText("");
        txtCor.setText("");
        boolean permitido = cpfSelecionado != null;
        txtPlaca.setEditable(permitido);
        txtModelo.setEditable(permitido);
        txtCor.setEditable(permitido);
        btnSalvarVeiculo.setEnabled(permitido);
        btnExcluirVeiculo.setEnabled(false);
        btnSalvarVeiculo.setToolTipText(permitido ? null : "Salve ou selecione um cliente primeiro");
        if (permitido) {
            for (Veiculo veiculo : Sistema.clientes().listarVeiculos(cpfSelecionado)) {
                tabelaVeiculos.adicionar(veiculo.getPlaca(), veiculo.getModelo(), veiculo.getCor());
            }
        }
    }

    private void mostrarVeiculo() {
        int linha = tabelaVeiculos.getSelectedRow();
        btnExcluirVeiculo.setEnabled(linha >= 0);
        if (linha >= 0) {
            txtPlaca.setText(tabelaVeiculos.getValueAt(linha, 0).toString());
            txtModelo.setText(tabelaVeiculos.getValueAt(linha, 1).toString());
            txtCor.setText(tabelaVeiculos.getValueAt(linha, 2).toString());
        }
    }

    private void salvarVeiculo() {
        Veiculo existente = Sistema.clientes().buscarVeiculo(txtPlaca.getText());
        if (existente != null && !existente.getCpfCliente().equals(cpfSelecionado)
                && !Mensagens.confirmar(janela, "A placa " + existente.getPlaca()
                        + " já pertence a outro cliente.\nDeseja transferir o veículo para este cliente?")) {
            return;
        }
        try {
            Sistema.clientes().salvarVeiculo(
                    new Veiculo(txtPlaca.getText(), txtModelo.getText(), txtCor.getText(), cpfSelecionado));
            carregarVeiculos();
            Mensagens.sucesso(janela, existente == null ? "Veículo cadastrado." : "Veículo atualizado.");
        } catch (ExcecaoParkControl e) {
            Mensagens.aviso(janela, e.getMessage());
        }
    }

    private void excluirVeiculo() {
        String placa = tabelaVeiculos.getValueAt(tabelaVeiculos.getSelectedRow(), 0).toString();
        if (!Mensagens.confirmar(janela, "Excluir o veículo " + placa + "?")) {
            return;
        }
        try {
            Sistema.clientes().excluirVeiculo(placa);
            carregarVeiculos();
            Mensagens.sucesso(janela, "Veículo excluído.");
        } catch (ExcecaoParkControl e) {
            Mensagens.aviso(janela, e.getMessage());
        }
    }

    public JFrame getJanela() {
        return janela;
    }
}
