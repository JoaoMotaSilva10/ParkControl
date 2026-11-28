package view;

import java.awt.BorderLayout;
import java.awt.EventQueue;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;

import exception.ArquivoDadosException;
import exception.DadosInvalidosException;
import model.Movimentacao;
import model.RegistroHistorico;
import model.ResumoPeriodo;
import service.Sistema;
import util.Formatador;
import view.componentes.Arquivos;
import view.componentes.BotaoPadrao;
import view.componentes.CartaoIndicador;
import view.componentes.Estrutura;
import view.componentes.Mensagens;
import view.componentes.PainelCartao;
import view.componentes.Tabela;
import view.componentes.Tela;
import view.componentes.Tema;

/** Relatórios por período, histórico e exportações. */
public class ReportsWindow {

    private static final String EXPORTAR_MOVIMENTACOES = "Movimentações (CSV)";
    private static final String EXPORTAR_HISTORICO = "Histórico (CSV)";
    private static final String EXPORTAR_CLIENTES = "Clientes (CSV)";
    private static final String EXPORTAR_VEICULOS = "Veículos (CSV)";
    private static final String EXPORTAR_RESUMO = "Resumo do período (TXT)";

    private JFrame frame;
    private JTextField txtInicio;
    private JTextField txtFim;
    private JComboBox<String> cbExportacao;
    private CartaoIndicador cartaoEntradas;
    private CartaoIndicador cartaoSaidas;
    private CartaoIndicador cartaoFaturamento;
    private CartaoIndicador cartaoPerdidos;
    private Tabela tabelaMovimentacoes;
    private Tabela tabelaHistorico;

    /** Período do último filtro aplicado com sucesso. */
    private LocalDate inicio = LocalDate.now().minusDays(7);
    private LocalDate fim = LocalDate.now();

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
                    ReportsWindow window = new ReportsWindow();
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
    public ReportsWindow() {
        initialize();
        carregarPeriodo();
    }

    /**
     * Initialize the contents of the frame.
     */
    private void initialize() {
        frame = new JFrame();
        JPanel conteudo = Estrutura.montar(frame, Tela.RELATORIOS, "Consulta por período, histórico e exportação");

        JPanel topo = new JPanel(new BorderLayout(0, 12));
        topo.setOpaque(false);
        topo.add(criarFiltro(), BorderLayout.NORTH);
        topo.add(criarIndicadores(), BorderLayout.CENTER);
        conteudo.add(topo, BorderLayout.NORTH);

        tabelaMovimentacoes = new Tabela("Ticket", "Placa", "Cliente", "Vaga", "Entrada", "Saída", "Valor",
                "Ticket perdido");
        tabelaMovimentacoes.larguras(120, 75, 140, 45, 120, 120, 80, 90);
        tabelaHistorico = new Tabela("Data e hora", "Operação", "Identificação", "Descrição");
        tabelaHistorico.larguras(120, 100, 130, 300);

        JTabbedPane abas = new JTabbedPane();
        abas.addTab("Movimentações", criarRolagem(tabelaMovimentacoes));
        abas.addTab("Histórico de operações", criarRolagem(tabelaHistorico));
        conteudo.add(abas, BorderLayout.CENTER);
    }

    private JPanel criarFiltro() {
        PainelCartao painel = new PainelCartao(new BorderLayout());
        painel.setBorder(Tema.margem(10));

        JPanel periodo = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        periodo.setOpaque(false);
        txtInicio = Tema.campo(9);
        txtInicio.setText(Formatador.data(inicio));
        txtInicio.addActionListener(e -> filtrar());
        txtFim = Tema.campo(9);
        txtFim.setText(Formatador.data(fim));
        txtFim.addActionListener(e -> filtrar());
        BotaoPadrao btnFiltrar = new BotaoPadrao("Filtrar", BotaoPadrao.Estilo.PRIMARIO);
        btnFiltrar.addActionListener(e -> filtrar());
        BotaoPadrao btnHoje = new BotaoPadrao("Hoje", BotaoPadrao.Estilo.NEUTRO);
        btnHoje.addActionListener(e -> filtrarHoje());
        periodo.add(Tema.rotulo("De"));
        periodo.add(txtInicio);
        periodo.add(Tema.rotulo("até"));
        periodo.add(txtFim);
        periodo.add(btnFiltrar);
        periodo.add(btnHoje);
        painel.add(periodo, BorderLayout.WEST);

        JPanel exportacao = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        exportacao.setOpaque(false);
        cbExportacao = new JComboBox<>(new String[] { EXPORTAR_MOVIMENTACOES, EXPORTAR_HISTORICO, EXPORTAR_CLIENTES,
                EXPORTAR_VEICULOS, EXPORTAR_RESUMO });
        Tema.ajustarAltura(cbExportacao);
        BotaoPadrao btnExportar = new BotaoPadrao("Exportar", BotaoPadrao.Estilo.SUCESSO);
        btnExportar.addActionListener(e -> exportar());
        exportacao.add(cbExportacao);
        exportacao.add(btnExportar);
        painel.add(exportacao, BorderLayout.EAST);
        return painel;
    }

    private JPanel criarIndicadores() {
        cartaoEntradas = new CartaoIndicador("Entradas", Tema.AZUL);
        cartaoSaidas = new CartaoIndicador("Saídas", Tema.AZUL);
        cartaoFaturamento = new CartaoIndicador("Faturamento simulado", Tema.VERDE);
        cartaoPerdidos = new CartaoIndicador("Tickets perdidos", Tema.VERMELHO);
        JPanel painel = new JPanel(new GridLayout(1, 4, 12, 0));
        painel.setOpaque(false);
        painel.add(cartaoEntradas);
        painel.add(cartaoSaidas);
        painel.add(cartaoFaturamento);
        painel.add(cartaoPerdidos);
        return painel;
    }

    private JScrollPane criarRolagem(Tabela tabela) {
        JScrollPane rolagem = new JScrollPane(tabela);
        rolagem.setBorder(BorderFactory.createEmptyBorder());
        return rolagem;
    }

    // ----------------------------------------------------------------- filtro

    private void filtrarHoje() {
        String hoje = Formatador.data(LocalDate.now());
        txtInicio.setText(hoje);
        txtFim.setText(hoje);
        filtrar();
    }

    private void filtrar() {
        try {
            LocalDate novoInicio = Formatador.lerData(txtInicio.getText());
            LocalDate novoFim = Formatador.lerData(txtFim.getText());
            Sistema.relatorios().validarPeriodo(novoInicio, novoFim);
            inicio = novoInicio;
            fim = novoFim;
            carregarPeriodo();
        } catch (DateTimeParseException e) {
            Mensagens.aviso(frame, "Informe datas válidas no formato dd/mm/aaaa.");
        } catch (DadosInvalidosException e) {
            Mensagens.aviso(frame, e.getMessage());
        }
    }

    private void carregarPeriodo() {
        ResumoPeriodo resumo = Sistema.relatorios().resumir(inicio, fim);
        cartaoEntradas.setValor(resumo.getEntradas());
        cartaoSaidas.setValor(resumo.getSaidas());
        cartaoFaturamento.setValor(Formatador.moeda(resumo.getFaturamento()));
        cartaoPerdidos.setValor(resumo.getTicketsPerdidos());

        tabelaMovimentacoes.limpar();
        for (Movimentacao m : Sistema.relatorios().listarMovimentacoes(inicio, fim)) {
            tabelaMovimentacoes.adicionar(m.getNumeroTicket(), m.getPlaca(), m.getNomeCliente(), m.getCodigoVaga(),
                    Formatador.dataHora(m.getEntrada()),
                    m.estaAtiva() ? "Estacionado" : Formatador.dataHora(m.getSaida()),
                    Formatador.moeda(m.getValor()), m.isTicketPerdido() ? "Sim" : "Não");
        }
        tabelaHistorico.limpar();
        for (RegistroHistorico r : Sistema.relatorios().listarHistorico(inicio, fim)) {
            tabelaHistorico.adicionar(Formatador.dataHora(r.getDataHora()), r.getTipo().getDescricao(),
                    r.getIdentificacao(), r.getDescricao());
        }
    }

    // ------------------------------------------------------------- exportação

    private void exportar() {
        String opcao = (String) cbExportacao.getSelectedItem();
        boolean resumo = EXPORTAR_RESUMO.equals(opcao);
        String extensao = resumo ? "txt" : "csv";
        Path destino = Arquivos.escolherDestino(frame, sugerirNome(opcao) + "." + extensao, extensao);
        if (destino == null) {
            return;
        }
        try {
            gravar(opcao, destino);
            Mensagens.sucesso(frame, "Arquivo exportado: " + destino.getFileName());
        } catch (ArquivoDadosException e) {
            Mensagens.erro(frame, e.getMessage());
        }
    }

    private String sugerirNome(String opcao) {
        switch (opcao) {
        case EXPORTAR_HISTORICO:
            return "historico";
        case EXPORTAR_CLIENTES:
            return "clientes";
        case EXPORTAR_VEICULOS:
            return "veiculos";
        case EXPORTAR_RESUMO:
            return "resumo";
        default:
            return "movimentacoes";
        }
    }

    private void gravar(String opcao, Path destino) throws ArquivoDadosException {
        switch (opcao) {
        case EXPORTAR_HISTORICO:
            Sistema.relatorios().exportarHistoricoCsv(destino, Sistema.relatorios().listarHistorico(inicio, fim));
            break;
        case EXPORTAR_CLIENTES:
            Sistema.relatorios().exportarClientesCsv(destino);
            break;
        case EXPORTAR_VEICULOS:
            Sistema.relatorios().exportarVeiculosCsv(destino);
            break;
        case EXPORTAR_RESUMO:
            Sistema.relatorios().exportarResumoTxt(destino, inicio, fim);
            break;
        default:
            Sistema.relatorios().exportarMovimentacoesCsv(destino,
                    Sistema.relatorios().listarMovimentacoes(inicio, fim));
        }
    }

    public JFrame getFrame() {
        return frame;
    }
}
