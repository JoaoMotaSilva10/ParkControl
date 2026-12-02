package view;

import java.awt.BorderLayout;
import java.awt.EventQueue;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;

import excecao.ExcecaoDadosInvalidos;
import modelo.Movimentacao;
import modelo.RegistroHistorico;
import modelo.ResumoPeriodo;
import servico.Sistema;
import util.Formatador;
import view.componentes.BotaoPadrao;
import view.componentes.CartaoIndicador;
import view.componentes.Estrutura;
import view.componentes.Mensagens;
import view.componentes.PainelCartao;
import view.componentes.Tabela;
import view.componentes.ItemTela;
import view.componentes.Tema;

/** Relatórios por período e histórico de operações. */
public class TelaRelatorios {

    private JFrame janela;
    private JTextField txtInicio;
    private JTextField txtFim;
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
                    TelaRelatorios tela = new TelaRelatorios();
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
    public TelaRelatorios() {
        inicializar();
        carregarPeriodo();
    }

    /**
     * Monta o conteúdo da janela.
     */
    private void inicializar() {
        janela = new JFrame();
        JPanel conteudo = Estrutura.montar(janela, ItemTela.RELATORIOS, "Consulta por período e histórico de operações");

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
        txtInicio.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                filtrar();
            }
        });
        txtFim = Tema.campo(9);
        txtFim.setText(Formatador.data(fim));
        txtFim.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                filtrar();
            }
        });
        BotaoPadrao btnFiltrar = new BotaoPadrao("Filtrar", BotaoPadrao.Estilo.PRIMARIO);
        btnFiltrar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                filtrar();
            }
        });
        BotaoPadrao btnHoje = new BotaoPadrao("Hoje", BotaoPadrao.Estilo.NEUTRO);
        btnHoje.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                filtrarHoje();
            }
        });
        periodo.add(Tema.rotulo("De"));
        periodo.add(txtInicio);
        periodo.add(Tema.rotulo("até"));
        periodo.add(txtFim);
        periodo.add(btnFiltrar);
        periodo.add(btnHoje);
        painel.add(periodo, BorderLayout.WEST);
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
            Mensagens.aviso(janela, "Informe datas válidas no formato dd/mm/aaaa.");
        } catch (ExcecaoDadosInvalidos e) {
            Mensagens.aviso(janela, e.getMessage());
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

    public JFrame getJanela() {
        return janela;
    }
}
