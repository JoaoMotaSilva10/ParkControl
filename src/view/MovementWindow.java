package view;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.EventQueue;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.LocalDateTime;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

import exception.ArquivoDadosException;
import exception.DadosInvalidosException;
import exception.EstacionamentoLotadoException;
import exception.MovimentacaoNaoEncontradaException;
import exception.ParkControlException;
import exception.VagaIndisponivelException;
import exception.VeiculoJaEstacionadoException;
import model.Cliente;
import model.Movimentacao;
import model.Recibo;
import model.Ticket;
import model.Vaga;
import model.Veiculo;
import service.EstacionamentoService;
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

/** Entrada, saída e ticket perdido. */
public class MovementWindow {

    private static final int ABA_ENTRADA = 0;
    private static final int ABA_SAIDA = 1;
    private static final String[] TEXTOS_PREVISAO = { "Não informada", "30 minutos", "1 hora", "2 horas", "4 horas",
            "8 horas" };
    private static final int[] MINUTOS_PREVISAO = { 0, 30, 60, 120, 240, 480 };

    private JFrame frame;
    private JTabbedPane abas;
    private JTextField txtPlaca;
    private JComboBox<Cliente> cbCliente;
    private JTextField txtModelo;
    private JTextField txtCor;
    private JComboBox<Vaga> cbVaga;
    private JComboBox<String> cbPrevisao;
    private JTextField txtBuscaSaida;
    private JTextArea txtDadosSaida;
    private BotaoPadrao btnConfirmarSaida;
    private BotaoPadrao btnTicketPerdido;
    private Tabela tabelaAtivas;

    /** Movimentação localizada na aba de saída. */
    private Movimentacao localizada;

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
                    MovementWindow window = new MovementWindow();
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
    public MovementWindow() {
        initialize();
        carregarClientes();
        limparEntrada();
        limparSaida();
        atualizarListas();
    }

    /**
     * Initialize the contents of the frame.
     */
    private void initialize() {
        frame = new JFrame();
        JPanel conteudo = Estrutura.montar(frame, Tela.MOVIMENTACOES, "Registro de entradas, saídas e tickets perdidos");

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
        txtPlaca.addActionListener(e -> pesquisarPlaca());
        BotaoPadrao btnPesquisar = new BotaoPadrao("Pesquisar", BotaoPadrao.Estilo.PRIMARIO);
        btnPesquisar.addActionListener(e -> pesquisarPlaca());
        formulario.adicionarCampo("Placa * (ABC1234 ou ABC1D23)", lado(txtPlaca, btnPesquisar));

        cbCliente = new JComboBox<>();
        cbCliente.setRenderer(new ClienteRenderer());
        BotaoPadrao btnNovoCliente = new BotaoPadrao("Novo", BotaoPadrao.Estilo.NEUTRO);
        btnNovoCliente.setToolTipText("Abrir o cadastro de clientes");
        btnNovoCliente.addActionListener(e -> Navegador.abrir(frame, Tela.CLIENTES));
        formulario.adicionarCampo("Cliente *", lado(cbCliente, btnNovoCliente));

        txtModelo = Tema.campo(14);
        txtCor = Tema.campo(14);
        formulario.adicionarCampo("Modelo *", txtModelo);
        formulario.adicionarCampo("Cor *", txtCor);

        cbVaga = new JComboBox<>();
        formulario.adicionarCampo("Vaga disponível *", cbVaga);
        cbPrevisao = new JComboBox<>(TEXTOS_PREVISAO);
        formulario.adicionarCampo("Previsão de permanência", cbPrevisao);
        formulario.adicionarLinha(Tema.rotulo("A data e o horário são registrados na confirmação."));

        BotaoPadrao btnConfirmar = new BotaoPadrao("Confirmar entrada", BotaoPadrao.Estilo.SUCESSO);
        btnConfirmar.addActionListener(e -> confirmarEntrada());
        BotaoPadrao btnLimpar = new BotaoPadrao("Limpar", BotaoPadrao.Estilo.NEUTRO);
        btnLimpar.addActionListener(e -> limparEntrada());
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
        txtBuscaSaida.addActionListener(e -> localizar());
        BotaoPadrao btnLocalizar = new BotaoPadrao("Localizar", BotaoPadrao.Estilo.PRIMARIO);
        btnLocalizar.addActionListener(e -> localizar());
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
        btnConfirmarSaida.addActionListener(e -> confirmarSaida());
        btnTicketPerdido = new BotaoPadrao("Registrar ticket perdido", BotaoPadrao.Estilo.PERIGO);
        btnTicketPerdido.addActionListener(e -> registrarTicketPerdido());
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
        tabelaAtivas.getSelectionModel().addListSelectionListener(e -> {
            int linha = tabelaAtivas.getSelectedRow();
            if (!e.getValueIsAdjusting() && linha >= 0) {
                prepararSaida(tabelaAtivas.getValueAt(linha, 1).toString());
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
        for (Cliente cliente : Sistema.clientes().listarClientes()) {
            cbCliente.addItem(cliente);
        }
    }

    private void limparEntrada() {
        txtPlaca.setText("");
        txtModelo.setText("");
        txtCor.setText("");
        cbCliente.setSelectedIndex(-1);
        cbPrevisao.setSelectedIndex(0);
    }

    /** Preenche os dados quando a placa já está cadastrada. */
    private void pesquisarPlaca() {
        try {
            String placa = ValidacaoService.exigirPlaca(txtPlaca.getText());
            txtPlaca.setText(placa);
            Veiculo veiculo = Sistema.clientes().buscarVeiculo(placa);
            if (veiculo == null) {
                Mensagens.sucesso(frame, "Placa ainda não cadastrada. Preencha os dados do veículo e do cliente.");
                return;
            }
            txtModelo.setText(veiculo.getModelo());
            txtCor.setText(veiculo.getCor());
            selecionarCliente(veiculo.getCpfCliente());
        } catch (DadosInvalidosException e) {
            Mensagens.aviso(frame, e.getMessage());
        }
    }

    private void selecionarCliente(String cpf) {
        for (int i = 0; i < cbCliente.getItemCount(); i++) {
            if (cbCliente.getItemAt(i).getCpf().equals(cpf)) {
                cbCliente.setSelectedIndex(i);
            }
        }
    }

    private void confirmarEntrada() {
        Cliente cliente = (Cliente) cbCliente.getSelectedItem();
        Vaga vaga = (Vaga) cbVaga.getSelectedItem();
        String cpf = cliente == null ? null : cliente.getCpf();
        if (cliente != null && !confirmarTrocaDeCliente(cpf)) {
            return;
        }
        Veiculo veiculo = new Veiculo(txtPlaca.getText(), txtModelo.getText(), txtCor.getText(), cpf);
        try {
            Ticket ticket = Sistema.estacionamento().registrarEntrada(veiculo, vaga == null ? null : vaga.getCodigo(),
                    MINUTOS_PREVISAO[cbPrevisao.getSelectedIndex()]);
            limparEntrada();
            atualizarListas();
            new ComprovanteDialog(frame, ticket).setVisible(true);
        } catch (VeiculoJaEstacionadoException e) {
            Mensagens.aviso(frame, e.getMessage() + "\nA movimentação atual será exibida.");
            prepararSaida(e.getMovimentacao().getPlaca());
        } catch (EstacionamentoLotadoException e) {
            Mensagens.aviso(frame, e.getMessage());
        } catch (VagaIndisponivelException e) {
            atualizarListas();
            Mensagens.aviso(frame, e.getMessage());
        } catch (ArquivoDadosException e) {
            Mensagens.erro(frame, e.getMessage());
        } catch (ParkControlException e) {
            Mensagens.aviso(frame, e.getMessage());
        }
    }

    /** RN03: a placa já cadastrada é atualizada; trocar o dono exige confirmação. */
    private boolean confirmarTrocaDeCliente(String cpf) {
        String placa = ValidacaoService.normalizarPlaca(txtPlaca.getText());
        Veiculo existente = Sistema.clientes().buscarVeiculo(placa);
        boolean estacionado = false;
        for (Movimentacao ativa : Sistema.estacionamento().listarAtivas()) {
            estacionado |= ativa.getPlaca().equals(placa);
        }
        if (existente == null || estacionado || existente.getCpfCliente().equals(cpf)) {
            return true;
        }
        return Mensagens.confirmar(frame, "A placa " + placa + " está cadastrada para outro cliente.\n"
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
            Recibo previa = Sistema.estacionamento().simularSaida(encontrada, EstacionamentoService.agora(), false);
            localizada = encontrada;
            txtDadosSaida.setText(descreverSaida(previa));
            btnConfirmarSaida.setEnabled(true);
            btnTicketPerdido.setEnabled(true);
        } catch (MovimentacaoNaoEncontradaException | DadosInvalidosException e) {
            limparSaida();
            txtBuscaSaida.setText(texto);
            Mensagens.aviso(frame, e.getMessage());
        }
    }

    private String descreverSaida(Recibo previa) {
        return "Ticket:  " + localizada.getNumeroTicket() + "\n"
                + "Placa:   " + localizada.getPlaca() + "\n"
                + "Modelo:  " + localizada.getModelo() + "\n"
                + "Cliente: " + localizada.getNomeCliente() + "\n"
                + "Vaga:    " + localizada.getCodigoVaga() + "\n"
                + "Entrada: " + Formatador.dataHora(localizada.getEntrada()) + "\n"
                + "Previsão: " + Formatador.dataHora(localizada.getPrevisaoSaida()) + "\n\n"
                + "Permanência: " + Formatador.duracao(previa.getMinutos()) + "\n"
                + "Valor simulado: " + Formatador.moeda(previa.getTotal()) + "\n";
    }

    private void confirmarSaida() {
        LocalDateTime momento = EstacionamentoService.agora();
        try {
            Recibo previa = Sistema.estacionamento().simularSaida(localizada, momento, false);
            if (Mensagens.confirmar(frame, "Confirmar a saída do veículo " + localizada.getPlaca() + "?\nValor simulado: "
                    + Formatador.moeda(previa.getTotal()))) {
                concluir(Sistema.estacionamento().registrarSaida(localizada.getNumeroTicket(), momento));
            }
        } catch (ArquivoDadosException e) {
            Mensagens.erro(frame, e.getMessage());
        } catch (ParkControlException e) {
            Mensagens.aviso(frame, e.getMessage());
        }
    }

    /** RN08: confirma o CPF do cliente antes de registrar a ocorrência. */
    private void registrarTicketPerdido() {
        LocalDateTime momento = EstacionamentoService.agora();
        try {
            Recibo previa = Sistema.estacionamento().simularSaida(localizada, momento, true);
            String cpf = JOptionPane.showInputDialog(frame, "Ticket perdido - veículo " + localizada.getPlaca()
                    + " de " + localizada.getNomeCliente()
                    + "\nEstadia: " + Formatador.moeda(previa.getValorPermanencia())
                    + " + taxa: " + Formatador.moeda(previa.getTaxaTicketPerdido())
                    + " = " + Formatador.moeda(previa.getTotal())
                    + "\n\nInforme o CPF do cliente para confirmar a saída:", "ParkControl",
                    JOptionPane.QUESTION_MESSAGE);
            if (cpf != null) {
                concluir(Sistema.estacionamento().registrarTicketPerdido(localizada.getPlaca(), cpf, momento));
            }
        } catch (ArquivoDadosException e) {
            Mensagens.erro(frame, e.getMessage());
        } catch (ParkControlException e) {
            Mensagens.aviso(frame, e.getMessage());
        }
    }

    private void concluir(Recibo recibo) {
        limparSaida();
        atualizarListas();
        new ComprovanteDialog(frame, recibo).setVisible(true);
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

    /** Mostra o nome e o CPF do cliente na lista. */
    private static class ClienteRenderer extends DefaultListCellRenderer {
        private static final long serialVersionUID = 1L;

        @Override
        public Component getListCellRendererComponent(JList<?> lista, Object valor, int indice, boolean selecionado,
                boolean foco) {
            JLabel rotulo = (JLabel) super.getListCellRendererComponent(lista, valor, indice, selecionado, foco);
            if (valor instanceof Cliente) {
                Cliente cliente = (Cliente) valor;
                rotulo.setText(cliente.getNome() + " - " + Formatador.cpf(cliente.getCpf()));
            } else {
                rotulo.setText("Selecione o cliente");
            }
            return rotulo;
        }
    }

    public JFrame getFrame() {
        return frame;
    }
}
