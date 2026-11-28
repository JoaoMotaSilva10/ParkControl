package view;

import java.awt.BorderLayout;
import java.awt.EventQueue;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

import model.RegistroHistorico;
import model.ResumoPeriodo;
import service.Sistema;
import util.Formatador;
import view.componentes.BotaoPadrao;
import view.componentes.CartaoIndicador;
import view.componentes.Estrutura;
import view.componentes.GraficoBarras;
import view.componentes.PainelCartao;
import view.componentes.Tabela;
import view.componentes.Tela;
import view.componentes.Tema;

/** Dashboard com os indicadores do estacionamento. */
public class MainWindow {

    private static final int DIAS_DO_GRAFICO = 7;
    private static final int ATIVIDADES_RECENTES = 12;

    private JFrame frame;
    private CartaoIndicador cartaoTotal;
    private CartaoIndicador cartaoLivres;
    private CartaoIndicador cartaoOcupadas;
    private CartaoIndicador cartaoEntradas;
    private CartaoIndicador cartaoSaidas;
    private CartaoIndicador cartaoFaturamento;
    private CartaoIndicador cartaoPerdidos;
    private GraficoBarras grafico;
    private Tabela tabelaAtividades;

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
                    MainWindow window = new MainWindow();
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
    public MainWindow() {
        initialize();
        atualizarDados();
    }

    /**
     * Initialize the contents of the frame.
     */
    private void initialize() {
        frame = new JFrame();
        JPanel conteudo = Estrutura.montar(frame, Tela.DASHBOARD, "Visão geral da operação de hoje");
        conteudo.add(criarIndicadores(), BorderLayout.NORTH);

        JPanel inferior = new JPanel(new GridLayout(1, 2, 16, 0));
        inferior.setOpaque(false);
        inferior.add(criarPainelAtividades());
        inferior.add(criarPainelLateral());
        conteudo.add(inferior, BorderLayout.CENTER);
    }

    private JPanel criarIndicadores() {
        cartaoTotal = new CartaoIndicador("Total de vagas", Tema.CINZA);
        cartaoLivres = new CartaoIndicador("Vagas livres", Tema.VERDE);
        cartaoOcupadas = new CartaoIndicador("Vagas ocupadas", Tema.VERMELHO);
        cartaoEntradas = new CartaoIndicador("Entradas hoje", Tema.AZUL);
        cartaoSaidas = new CartaoIndicador("Saídas hoje", Tema.AZUL);
        cartaoFaturamento = new CartaoIndicador("Faturamento simulado hoje", Tema.VERDE);
        cartaoPerdidos = new CartaoIndicador("Tickets perdidos hoje", Tema.VERMELHO);

        ligar(cartaoTotal, Tela.VAGAS);
        ligar(cartaoLivres, Tela.VAGAS);
        ligar(cartaoOcupadas, Tela.VAGAS);
        ligar(cartaoEntradas, Tela.MOVIMENTACOES);
        ligar(cartaoSaidas, Tela.MOVIMENTACOES);
        ligar(cartaoFaturamento, Tela.RELATORIOS);
        ligar(cartaoPerdidos, Tela.RELATORIOS);

        JPanel linha1 = criarLinha(cartaoTotal, cartaoLivres, cartaoOcupadas);
        JPanel linha2 = criarLinha(cartaoEntradas, cartaoSaidas, cartaoFaturamento, cartaoPerdidos);
        JPanel painel = new JPanel(new GridLayout(2, 1, 0, 12));
        painel.setOpaque(false);
        painel.add(linha1);
        painel.add(linha2);
        return painel;
    }

    private JPanel criarLinha(CartaoIndicador... cartoes) {
        JPanel linha = new JPanel(new GridLayout(1, cartoes.length, 12, 0));
        linha.setOpaque(false);
        for (CartaoIndicador cartao : cartoes) {
            linha.add(cartao);
        }
        return linha;
    }

    private void ligar(CartaoIndicador cartao, Tela tela) {
        cartao.aoClicar("Abrir " + tela.getTitulo(), () -> Navegador.abrir(frame, tela));
    }

    private JPanel criarPainelAtividades() {
        PainelCartao painel = new PainelCartao(new BorderLayout(0, 10));
        painel.add(Tema.titulo("Atividades recentes", 15), BorderLayout.NORTH);
        tabelaAtividades = new Tabela("Data e hora", "Operação", "Descrição");
        tabelaAtividades.larguras(120, 105, 195);
        JScrollPane rolagem = new JScrollPane(tabelaAtividades);
        rolagem.setBorder(BorderFactory.createLineBorder(Tema.BORDA));
        painel.add(rolagem, BorderLayout.CENTER);
        return painel;
    }

    private JPanel criarPainelLateral() {
        PainelCartao painelGrafico = new PainelCartao(new BorderLayout(0, 8));
        painelGrafico.add(Tema.titulo("Entradas nos últimos 7 dias", 15), BorderLayout.NORTH);
        grafico = new GraficoBarras();
        painelGrafico.add(grafico, BorderLayout.CENTER);

        PainelCartao painelAtalhos = new PainelCartao(new BorderLayout(0, 10));
        painelAtalhos.add(Tema.titulo("Atalhos", 15), BorderLayout.NORTH);
        JPanel botoes = new JPanel(new GridLayout(2, 3, 8, 8));
        botoes.setOpaque(false);
        for (Tela tela : Tela.values()) {
            if (tela != Tela.DASHBOARD) {
                BotaoPadrao botao = new BotaoPadrao(tela.getTitulo(), BotaoPadrao.Estilo.PRIMARIO);
                botao.addActionListener(e -> Navegador.abrir(frame, tela));
                botoes.add(botao);
            }
        }
        BotaoPadrao btnConfiguracoes = new BotaoPadrao("Configurações", BotaoPadrao.Estilo.NEUTRO);
        btnConfiguracoes.addActionListener(e -> abrirConfiguracoes());
        botoes.add(btnConfiguracoes);
        painelAtalhos.add(botoes, BorderLayout.CENTER);

        JPanel lateral = new JPanel(new BorderLayout(0, 16));
        lateral.setOpaque(false);
        lateral.add(painelGrafico, BorderLayout.CENTER);
        lateral.add(painelAtalhos, BorderLayout.SOUTH);
        return lateral;
    }

    private void abrirConfiguracoes() {
        new ConfiguracaoDialog(frame).setVisible(true);
        atualizarDados();
    }

    private void atualizarDados() {
        int total = Sistema.estacionamento().listarVagas().size();
        int livres = Sistema.estacionamento().listarVagasLivres().size();
        LocalDate hoje = LocalDate.now();
        ResumoPeriodo resumo = Sistema.relatorios().resumir(hoje, hoje);

        cartaoTotal.setValor(total);
        cartaoLivres.setValor(livres);
        cartaoOcupadas.setValor(total - livres);
        cartaoEntradas.setValor(resumo.getEntradas());
        cartaoSaidas.setValor(resumo.getSaidas());
        cartaoFaturamento.setValor(Formatador.moeda(resumo.getFaturamento()));
        cartaoPerdidos.setValor(resumo.getTicketsPerdidos());

        grafico.limpar();
        for (int i = DIAS_DO_GRAFICO - 1; i >= 0; i--) {
            LocalDate dia = hoje.minusDays(i);
            grafico.adicionar(dia.format(DateTimeFormatter.ofPattern("dd/MM")),
                    Sistema.relatorios().resumir(dia, dia).getEntradas());
        }

        tabelaAtividades.limpar();
        for (RegistroHistorico registro : Sistema.relatorios().listarAtividadesRecentes(ATIVIDADES_RECENTES)) {
            tabelaAtividades.adicionar(Formatador.dataHora(registro.getDataHora()),
                    registro.getTipo().getDescricao(), registro.getDescricao());
        }
    }

    public JFrame getFrame() {
        return frame;
    }
}
