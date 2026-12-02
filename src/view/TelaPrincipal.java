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

import modelo.RegistroHistorico;
import modelo.ResumoPeriodo;
import servico.Sistema;
import util.Formatador;
import view.componentes.CartaoIndicador;
import view.componentes.Estrutura;
import view.componentes.GraficoBarras;
import view.componentes.PainelCartao;
import view.componentes.Tabela;
import view.componentes.ItemTela;
import view.componentes.Tema;

/** Painel com os indicadores do estacionamento. */
public class TelaPrincipal {

    private static final int DIAS_DO_GRAFICO = 7;
    private static final int ATIVIDADES_RECENTES = 12;

    private JFrame janela;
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
                    TelaPrincipal tela = new TelaPrincipal();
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
    public TelaPrincipal() {
        inicializar();
        atualizarDados();
    }

    /**
     * Monta o conteúdo da janela.
     */
    private void inicializar() {
        janela = new JFrame();
        JPanel conteudo = Estrutura.montar(janela, ItemTela.PAINEL, "Visão geral da operação de hoje");
        conteudo.add(criarIndicadores(), BorderLayout.NORTH);

        JPanel inferior = new JPanel(new GridLayout(1, 2, 16, 0));
        inferior.setOpaque(false);
        inferior.add(criarPainelAtividades());
        inferior.add(criarPainelGrafico());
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

        ligar(cartaoTotal, ItemTela.VAGAS);
        ligar(cartaoLivres, ItemTela.VAGAS);
        ligar(cartaoOcupadas, ItemTela.VAGAS);
        ligar(cartaoEntradas, ItemTela.MOVIMENTACOES);
        ligar(cartaoSaidas, ItemTela.MOVIMENTACOES);
        ligar(cartaoFaturamento, ItemTela.RELATORIOS);
        ligar(cartaoPerdidos, ItemTela.RELATORIOS);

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

    private void ligar(CartaoIndicador cartao, ItemTela tela) {
        cartao.aoClicar("Abrir " + tela.getTitulo(), new Runnable() {
            public void run() {
                Navegador.abrir(janela, tela);
            }
        });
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

    private JPanel criarPainelGrafico() {
        PainelCartao painelGrafico = new PainelCartao(new BorderLayout(0, 8));
        painelGrafico.add(Tema.titulo("Entradas nos últimos 7 dias", 15), BorderLayout.NORTH);
        grafico = new GraficoBarras();
        painelGrafico.add(grafico, BorderLayout.CENTER);
        return painelGrafico;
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

    public JFrame getJanela() {
        return janela;
    }
}
