package view;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.EventQueue;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;

import excecao.ExcecaoDadosInvalidos;
import excecao.ExcecaoEstacionamentoLotado;
import excecao.ExcecaoMovimentacaoNaoEncontrada;
import excecao.ExcecaoParkControl;
import excecao.ExcecaoVagaIndisponivel;
import excecao.ExcecaoVeiculoJaEstacionado;
import modelo.Cliente;
import modelo.Movimentacao;
import modelo.Recibo;
import modelo.Ticket;
import modelo.Vaga;
import modelo.Veiculo;
import servico.ServicoEstacionamento;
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

/** Entrada, saída e ticket perdido. */
public class TelaMovimentacoes {

    private static final int ABA_ENTRADA = 0;
    private static final int ABA_SAIDA = 1;

    private JFrame janela;
    private JTabbedPane abas;
    private JTextField txtPlaca;
    private JComboBox<String> cbCliente;
    /** Clientes na mesma ordem do combo; a posição 0 do combo é o aviso "Selecione o cliente". */
    private List<Cliente> clientesDoCombo = new ArrayList<>();
    private JTextField txtModelo;
    private JTextField txtCor;
    private JComboBox<Vaga> cbVaga;
    private JTextField txtBuscaSaida;
    private JTextArea txtDadosSaida;
    private BotaoPadrao btnConfirmarSaida;
    private BotaoPadrao btnTicketPerdido;
    private Tabela tabelaAtivas;

    /** Movimentação localizada na aba de saída. */
    private Movimentacao localizada;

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
                    TelaMovimentacoes tela = new TelaMovimentacoes();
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
    public TelaMovimentacoes() {
        inicializar();
        carregarClientes();
        limparEntrada();
        limparSaida();
        atualizarListas();
    }

    /**
     * Monta o conteúdo da janela.
     */
    private void inicializar() {
        janela = new JFrame();
        JPanel conteudo = Estrutura.montar(janela, ItemTela.MOVIMENTACOES, "Registro de entradas, saídas e tickets perdidos");

        abas = new JTabbedPane();
        abas.addTab("Registrar entrada", criarAbaEntrada());
        abas.addTab("Registrar saída", criarAbaSaida());
        conteudo.add(abas, BorderLayout.WEST);
        conteudo.add(criarPainelAtivas(), BorderLayout.CENTER);
    }

    private JPanel criarAbaEntrada() {
        JPanel aba = criarAba();
        Formulario formulario = new Formulario();

        txtPlaca = Tema.campo(14);
        txtPlaca.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                pesquisarPlaca();
            }
        });
        BotaoPadrao btnPesquisar = new BotaoPadrao("Pesquisar", BotaoPadrao.Estilo.PRIMARIO);
        btnPesquisar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                pesquisarPlaca();
            }
        });
        formulario.adicionarCampo("Placa * (ABC1234 ou ABC1D23)", lado(txtPlaca, btnPesquisar));

        cbCliente = new JComboBox<>();
        BotaoPadrao btnNovoCliente = new BotaoPadrao("Novo", BotaoPadrao.Estilo.NEUTRO);
        btnNovoCliente.setToolTipText("Abrir o cadastro de clientes");
        btnNovoCliente.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                Navegador.abrir(janela, ItemTela.CLIENTES);
            }
        });
        formulario.adicionarCampo("Cliente *", lado(cbCliente, btnNovoCliente));

        txtModelo = Tema.campo(14);
        txtCor = Tema.campo(14);
        formulario.adicionarCampo("Modelo *", txtModelo);
        formulario.adicionarCampo("Cor *", txtCor);

        cbVaga = new JComboBox<>();
        formulario.adicionarCampo("Vaga disponível *", cbVaga);
        formulario.adicionarLinha(Tema.rotulo("A data e o horário são registrados na confirmação."));

        BotaoPadrao btnConfirmar = new BotaoPadrao("Confirmar entrada", BotaoPadrao.Estilo.SUCESSO);
        btnConfirmar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                confirmarEntrada();
            }
        });
        BotaoPadrao btnLimpar = new BotaoPadrao("Limpar", BotaoPadrao.Estilo.NEUTRO);
        btnLimpar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                limparEntrada();
            }
        });
        formulario.adicionarLinha(btnConfirmar);
        formulario.adicionarLinha(btnLimpar);
        formulario.finalizar();
        aba.add(formulario, BorderLayout.CENTER);
        return aba;
    }

    private JPanel criarAbaSaida() {
        JPanel aba = criarAba();
        Formulario busca = new Formulario();
        txtBuscaSaida = Tema.campo(14);
        txtBuscaSaida.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                localizar();
            }
        });
        BotaoPadrao btnLocalizar = new BotaoPadrao("Localizar", BotaoPadrao.Estilo.PRIMARIO);
        btnLocalizar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                localizar();
            }
        });
        busca.adicionarCampo("Placa ou número do ticket *", lado(txtBuscaSaida, btnLocalizar));
        aba.add(busca, BorderLayout.NORTH);

        txtDadosSaida = new JTextArea();
        txtDadosSaida.setEditable(false);
        txtDadosSaida.setLineWrap(true);
        txtDadosSaida.setWrapStyleWord(true);
        txtDadosSaida.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        txtDadosSaida.setForeground(Tema.TEXTO);
        txtDadosSaida.setBackground(Tema.FUNDO);
        txtDadosSaida.setBorder(Tema.margem(10));
        aba.add(txtDadosSaida, BorderLayout.CENTER);

        btnConfirmarSaida = new BotaoPadrao("Confirmar saída", BotaoPadrao.Estilo.SUCESSO);
        btnConfirmarSaida.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                confirmarSaida();
            }
        });
        btnTicketPerdido = new BotaoPadrao("Registrar ticket perdido", BotaoPadrao.Estilo.PERIGO);
        btnTicketPerdido.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                registrarTicketPerdido();
            }
        });
        JPanel botoes = new JPanel(new GridLayout(2, 1, 0, 8));
        botoes.setOpaque(false);
        botoes.add(btnConfirmarSaida);
        botoes.add(btnTicketPerdido);
        aba.add(botoes, BorderLayout.SOUTH);
        return aba;
    }

    private JPanel criarAba() {
        JPanel aba = new JPanel(new BorderLayout(0, 10));
        aba.setBackground(Tema.SUPERFICIE);
        aba.setBorder(Tema.margem(16));
        aba.setPreferredSize(new Dimension(380, 0));
        return aba;
    }

    private JPanel lado(Component campo, Component botao) {
        JPanel painel = new JPanel(new BorderLayout(8, 0));
        painel.setOpaque(false);
        painel.add(campo, BorderLayout.CENTER);
        painel.add(botao, BorderLayout.EAST);
        return painel;
    }

    private JPanel criarPainelAtivas() {
        PainelCartao painel = new PainelCartao(new BorderLayout(0, 10));
        painel.add(Tema.titulo("Veículos estacionados", 15), BorderLayout.NORTH);
        tabelaAtivas = new Tabela("Ticket", "Placa", "Cliente", "Vaga", "Entrada");
        tabelaAtivas.larguras(120, 75, 130, 45, 125);
        tabelaAtivas.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            public void valueChanged(ListSelectionEvent e) {
                int linha = tabelaAtivas.getSelectedRow();
                if (!e.getValueIsAdjusting() && linha >= 0) {
                    prepararSaida(tabelaAtivas.getValueAt(linha, 1).toString());
                }
            }
        });
        JScrollPane rolagem = new JScrollPane(tabelaAtivas);
        rolagem.setBorder(BorderFactory.createLineBorder(Tema.BORDA));
        painel.add(rolagem, BorderLayout.CENTER);
        painel.add(Tema.rotulo("Selecione um veículo para registrar a saída."), BorderLayout.SOUTH);
        return painel;
    }

    // ---------------------------------------------------------------- entrada

    /** Abre a aba de entrada com a vaga escolhida na planta. */
    public void prepararEntrada(String codigoVaga) {
        abas.setSelectedIndex(ABA_ENTRADA);
        selecionarVaga(codigoVaga);
    }

    private void selecionarVaga(String codigo) {
        for (int i = 0; i < cbVaga.getItemCount(); i++) {
            if (cbVaga.getItemAt(i).getCodigo().equals(codigo)) {
                cbVaga.setSelectedIndex(i);
            }
        }
    }

    private void carregarClientes() {
        cbCliente.addItem("Selecione o cliente");
        clientesDoCombo = Sistema.clientes().listarClientes();
        for (Cliente cliente : clientesDoCombo) {
            cbCliente.addItem(cliente.getNome() + " - " + Formatador.cpf(cliente.getCpf()));
        }
    }

    /** Cliente escolhido no combo, ou null se nenhum foi escolhido. */
    private Cliente clienteSelecionado() {
        int indice = cbCliente.getSelectedIndex();
        if (indice <= 0) {
            return null;
        }
        return clientesDoCombo.get(indice - 1);
    }

    private void limparEntrada() {
        txtPlaca.setText("");
        txtModelo.setText("");
        txtCor.setText("");
        cbCliente.setSelectedIndex(0);
    }

    /** Preenche os dados quando a placa já está cadastrada. */
    private void pesquisarPlaca() {
        try {
            String placa = ServicoValidacao.exigirPlaca(txtPlaca.getText());
            txtPlaca.setText(placa);
            Veiculo veiculo = Sistema.clientes().buscarVeiculo(placa);
            if (veiculo == null) {
                Mensagens.sucesso(janela, "Placa ainda não cadastrada. Preencha os dados do veículo e do cliente.");
                return;
            }
            txtModelo.setText(veiculo.getModelo());
            txtCor.setText(veiculo.getCor());
            selecionarCliente(veiculo.getCpfCliente());
        } catch (ExcecaoDadosInvalidos e) {
            Mensagens.aviso(janela, e.getMessage());
        }
    }

    private void selecionarCliente(String cpf) {
        for (int i = 0; i < clientesDoCombo.size(); i++) {
            if (clientesDoCombo.get(i).getCpf().equals(cpf)) {
                cbCliente.setSelectedIndex(i + 1);
            }
        }
    }

    private void confirmarEntrada() {
        Cliente cliente = clienteSelecionado();
        Vaga vaga = (Vaga) cbVaga.getSelectedItem();
        String cpf = cliente == null ? null : cliente.getCpf();
        if (cliente != null && !confirmarTrocaDeCliente(cpf)) {
            return;
        }
        Veiculo veiculo = new Veiculo(txtPlaca.getText(), txtModelo.getText(), txtCor.getText(), cpf);
        try {
            Ticket ticket = Sistema.estacionamento().registrarEntrada(veiculo, vaga == null ? null : vaga.getCodigo());
            limparEntrada();
            atualizarListas();
            new DialogoComprovante(janela, ticket).setVisible(true);
        } catch (ExcecaoVeiculoJaEstacionado e) {
            Mensagens.aviso(janela, e.getMessage() + "\nA movimentação atual será exibida.");
            prepararSaida(e.getMovimentacao().getPlaca());
        } catch (ExcecaoEstacionamentoLotado e) {
            Mensagens.aviso(janela, e.getMessage());
        } catch (ExcecaoVagaIndisponivel e) {
            atualizarListas();
            Mensagens.aviso(janela, e.getMessage());
        } catch (ExcecaoParkControl e) {
            Mensagens.aviso(janela, e.getMessage());
        }
    }

    /** RN03: a placa já cadastrada é atualizada; trocar o dono exige confirmação. */
    private boolean confirmarTrocaDeCliente(String cpf) {
        String placa = ServicoValidacao.normalizarPlaca(txtPlaca.getText());
        Veiculo existente = Sistema.clientes().buscarVeiculo(placa);
        boolean estacionado = false;
        for (Movimentacao ativa : Sistema.estacionamento().listarAtivas()) {
            estacionado |= ativa.getPlaca().equals(placa);
        }
        if (existente == null || estacionado || existente.getCpfCliente().equals(cpf)) {
            return true;
        }
        return Mensagens.confirmar(janela, "A placa " + placa + " está cadastrada para outro cliente.\n"
                + "Deseja transferir o veículo para o cliente selecionado?");
    }

    // ------------------------------------------------------------------ saída

    /** Abre a aba de saída e localiza o veículo. */
    public void prepararSaida(String placa) {
        abas.setSelectedIndex(ABA_SAIDA);
        txtBuscaSaida.setText(placa);
        localizar();
    }

    private void limparSaida() {
        localizada = null;
        txtBuscaSaida.setText("");
        txtDadosSaida.setText("Nenhuma movimentação localizada.");
        btnConfirmarSaida.setEnabled(false);
        btnTicketPerdido.setEnabled(false);
    }

    private void localizar() {
        String texto = txtBuscaSaida.getText();
        try {
            Movimentacao encontrada = Sistema.estacionamento().buscarMovimentacaoAtiva(texto);
            Recibo previa = Sistema.estacionamento().simularSaida(encontrada, ServicoEstacionamento.agora(), false);
            localizada = encontrada;
            txtDadosSaida.setText(descreverSaida(previa));
            btnConfirmarSaida.setEnabled(true);
            btnTicketPerdido.setEnabled(true);
        } catch (ExcecaoMovimentacaoNaoEncontrada | ExcecaoDadosInvalidos e) {
            limparSaida();
            txtBuscaSaida.setText(texto);
            Mensagens.aviso(janela, e.getMessage());
        }
    }

    private String descreverSaida(Recibo previa) {
        return "Ticket:  " + localizada.getNumeroTicket() + "\n"
                + "Placa:   " + localizada.getPlaca() + "\n"
                + "Modelo:  " + localizada.getModelo() + "\n"
                + "Cliente: " + localizada.getNomeCliente() + "\n"
                + "Vaga:    " + localizada.getCodigoVaga() + "\n"
                + "Entrada: " + Formatador.dataHora(localizada.getEntrada()) + "\n\n"
                + "Permanência: " + Formatador.duracao(previa.getMinutos()) + "\n"
                + "Valor simulado: " + Formatador.moeda(previa.getTotal()) + "\n";
    }

    private void confirmarSaida() {
        LocalDateTime momento = ServicoEstacionamento.agora();
        try {
            Recibo previa = Sistema.estacionamento().simularSaida(localizada, momento, false);
            if (Mensagens.confirmar(janela, "Confirmar a saída do veículo " + localizada.getPlaca() + "?\nValor simulado: "
                    + Formatador.moeda(previa.getTotal()))) {
                concluir(Sistema.estacionamento().registrarSaida(localizada.getNumeroTicket(), momento));
            }
        } catch (ExcecaoParkControl e) {
            Mensagens.aviso(janela, e.getMessage());
        }
    }

    /** RN08: confirma o CPF do cliente antes de registrar a ocorrência. */
    private void registrarTicketPerdido() {
        LocalDateTime momento = ServicoEstacionamento.agora();
        try {
            Recibo previa = Sistema.estacionamento().simularSaida(localizada, momento, true);
            String cpf = JOptionPane.showInputDialog(janela, "Ticket perdido - veículo " + localizada.getPlaca()
                    + " de " + localizada.getNomeCliente()
                    + "\nEstadia: " + Formatador.moeda(previa.getValorPermanencia())
                    + " + taxa: " + Formatador.moeda(previa.getTaxaTicketPerdido())
                    + " = " + Formatador.moeda(previa.getTotal())
                    + "\n\nInforme o CPF do cliente para confirmar a saída:", "ParkControl",
                    JOptionPane.QUESTION_MESSAGE);
            if (cpf != null) {
                concluir(Sistema.estacionamento().registrarTicketPerdido(localizada.getPlaca(), cpf, momento));
            }
        } catch (ExcecaoParkControl e) {
            Mensagens.aviso(janela, e.getMessage());
        }
    }

    private void concluir(Recibo recibo) {
        limparSaida();
        atualizarListas();
        new DialogoComprovante(janela, recibo).setVisible(true);
    }

    // ----------------------------------------------------------------- listas

    private void atualizarListas() {
        tabelaAtivas.limpar();
        for (Movimentacao ativa : Sistema.estacionamento().listarAtivas()) {
            tabelaAtivas.adicionar(ativa.getNumeroTicket(), ativa.getPlaca(), ativa.getNomeCliente(),
                    ativa.getCodigoVaga(), Formatador.dataHora(ativa.getEntrada()));
        }
        cbVaga.removeAllItems();
        for (Vaga vaga : Sistema.estacionamento().listarVagasLivres()) {
            cbVaga.addItem(vaga);
        }
    }

    public JFrame getJanela() {
        return janela;
    }
}
