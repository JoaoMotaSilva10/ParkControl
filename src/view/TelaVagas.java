package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.EventQueue;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import modelo.Movimentacao;
import modelo.Vaga;
import servico.Sistema;
import util.Formatador;
import view.componentes.BotaoPadrao;
import view.componentes.BotaoVaga;
import view.componentes.Estrutura;
import view.componentes.Formulario;
import view.componentes.PainelCartao;
import view.componentes.ItemTela;
import view.componentes.Tema;

/** Planta interativa das vagas. */
public class TelaVagas {

    private JFrame janela;
    private JPanel painelPlanta;
    private JPanel painelDetalhes;
    private BotaoVaga selecionada;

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
                    TelaVagas tela = new TelaVagas();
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
    public TelaVagas() {
        inicializar();
        montarPlanta();
        mostrarOrientacao();
    }

    /**
     * Monta o conteúdo da janela.
     */
    private void inicializar() {
        janela = new JFrame();
        JPanel conteudo = Estrutura.montar(janela, ItemTela.VAGAS, "Clique em uma vaga para ver os detalhes e as ações");

        painelPlanta = new JPanel(new GridBagLayout());
        painelPlanta.setOpaque(false);

        PainelCartao cartaoPlanta = new PainelCartao(new BorderLayout(0, 10));
        cartaoPlanta.add(criarLegenda(), BorderLayout.NORTH);
        cartaoPlanta.add(painelPlanta, BorderLayout.CENTER);
        conteudo.add(cartaoPlanta, BorderLayout.CENTER);

        painelDetalhes = new PainelCartao(new BorderLayout());
        painelDetalhes.setPreferredSize(new Dimension(290, 0));
        conteudo.add(painelDetalhes, BorderLayout.EAST);
    }

    private JPanel criarLegenda() {
        JPanel legenda = new JPanel(new FlowLayout(FlowLayout.CENTER, 18, 0));
        legenda.setOpaque(false);
        legenda.add(criarItemLegenda("Livre (P)", Tema.VERDE, Tema.BORDA));
        legenda.add(criarItemLegenda("Ocupada (placa)", Tema.VERMELHO, Tema.BORDA));
        legenda.add(criarItemLegenda("Selecionada (contorno)", Tema.SUPERFICIE, Tema.AZUL_FORTE));
        return legenda;
    }

    private JPanel criarItemLegenda(String texto, Color fundo, Color borda) {
        JLabel cor = new JLabel();
        cor.setOpaque(true);
        cor.setBackground(fundo);
        cor.setPreferredSize(new Dimension(18, 18));
        cor.setBorder(BorderFactory.createLineBorder(borda, 2));
        JPanel item = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        item.setOpaque(false);
        item.add(cor);
        item.add(Tema.rotulo(texto));
        return item;
    }

    // ----------------------------------------------------------------- planta

    private void montarPlanta() {
        Map<String, List<Vaga>> porCorredor = new LinkedHashMap<>();
        for (Vaga vaga : Sistema.estacionamento().listarVagas()) {
            if (!porCorredor.containsKey(vaga.getCorredor())) {
                porCorredor.put(vaga.getCorredor(), new ArrayList<Vaga>());
            }
            porCorredor.get(vaga.getCorredor()).add(vaga);
        }
        int linha = 0;
        for (Map.Entry<String, List<Vaga>> corredor : porCorredor.entrySet()) {
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.gridy = linha++;
            gbc.weightx = 1;
            gbc.weighty = 1;
            gbc.fill = GridBagConstraints.BOTH;
            gbc.insets = new Insets(6, 0, 6, 0);
            painelPlanta.add(criarCorredor(corredor.getKey(), corredor.getValue()), gbc);
        }
    }

    /** Metade das vagas fica acima e metade abaixo da faixa do corredor. */
    private JPanel criarCorredor(String nome, List<Vaga> vagas) {
        int metade = (vagas.size() + 1) / 2;
        JLabel faixa = new JLabel("CORREDOR " + nome + "     →     →     →", SwingConstants.CENTER);
        faixa.setOpaque(true);
        faixa.setBackground(Tema.CINZA);
        faixa.setForeground(Tema.TEXTO_SUAVE);
        faixa.setFont(Tema.negrito(13));
        faixa.setPreferredSize(new Dimension(0, 26));
        faixa.setMinimumSize(new Dimension(0, 26));

        JPanel corredor = new JPanel(new GridBagLayout());
        corredor.setOpaque(false);
        corredor.add(criarFileira(vagas.subList(0, metade)), criarPosicao(0, 1));
        corredor.add(faixa, criarPosicao(1, 0));
        corredor.add(criarFileira(vagas.subList(metade, vagas.size())), criarPosicao(2, 1));
        return corredor;
    }

    private GridBagConstraints criarPosicao(int linha, double pesoVertical) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = linha;
        gbc.weightx = 1;
        gbc.weighty = pesoVertical;
        gbc.fill = GridBagConstraints.BOTH;
        return gbc;
    }

    private JPanel criarFileira(List<Vaga> vagas) {
        JPanel fileira = new JPanel(new GridLayout(1, 0, 4, 0));
        fileira.setOpaque(false);
        for (Vaga vaga : vagas) {
            BotaoVaga botao = new BotaoVaga(vaga, Sistema.estacionamento().buscarOcupacao(vaga.getCodigo()));
            botao.addActionListener(new ActionListener() {
                public void actionPerformed(ActionEvent e) {
                    selecionar(botao);
                }
            });
            fileira.add(botao);
        }
        return fileira;
    }

    // --------------------------------------------------------------- detalhes

    private void selecionar(BotaoVaga botao) {
        if (selecionada != null) {
            selecionada.setSelecionada(false);
        }
        selecionada = botao;
        selecionada.setSelecionada(true);
        mostrarDetalhes(botao.getVaga());
    }

    private void mostrarOrientacao() {
        Formulario orientacao = new Formulario();
        orientacao.adicionarLinha(Tema.titulo("Detalhes da vaga", 17));
        orientacao.adicionarLinha(Tema.rotulo("Nenhuma vaga selecionada."));
        orientacao.finalizar();
        trocarDetalhes(orientacao);
    }

    private void mostrarDetalhes(Vaga vaga) {
        Movimentacao ocupacao = Sistema.estacionamento().buscarOcupacao(vaga.getCodigo());
        Formulario detalhes = new Formulario();
        detalhes.adicionarLinha(Tema.titulo("Vaga " + vaga.getCodigo(), 20));
        adicionarDado(detalhes, "Situação", vaga.getSituacao().getDescricao());
        adicionarDado(detalhes, "Corredor", vaga.getCorredor());
        if (ocupacao == null) {
            BotaoPadrao btnEntrada = new BotaoPadrao("Registrar entrada", BotaoPadrao.Estilo.SUCESSO);
            btnEntrada.addActionListener(new ActionListener() {
                public void actionPerformed(ActionEvent e) {
                    Navegador.abrirEntrada(janela, vaga.getCodigo());
                }
            });
            detalhes.adicionarLinha(btnEntrada);
        } else {
            adicionarDado(detalhes, "Placa", ocupacao.getPlaca());
            adicionarDado(detalhes, "Modelo", ocupacao.getModelo());
            adicionarDado(detalhes, "Cliente", ocupacao.getNomeCliente());
            adicionarDado(detalhes, "Entrada", Formatador.dataHora(ocupacao.getEntrada()));
            adicionarDado(detalhes, "Ticket", ocupacao.getNumeroTicket());

            BotaoPadrao btnTicket = new BotaoPadrao("Ver ticket", BotaoPadrao.Estilo.NEUTRO);
            btnTicket.addActionListener(new ActionListener() {
                public void actionPerformed(ActionEvent e) {
                    new DialogoComprovante(janela, Sistema.estacionamento().gerarTicket(ocupacao)).setVisible(true);
                }
            });
            detalhes.adicionarLinha(btnTicket);

            BotaoPadrao btnSaida = new BotaoPadrao("Registrar saída", BotaoPadrao.Estilo.PRIMARIO);
            btnSaida.addActionListener(new ActionListener() {
                public void actionPerformed(ActionEvent e) {
                    Navegador.abrirSaida(janela, ocupacao.getPlaca());
                }
            });
            detalhes.adicionarLinha(btnSaida);
        }
        adicionarDado(detalhes, "Usos registrados",
                String.valueOf(Sistema.estacionamento().listarMovimentacoesDaVaga(vaga.getCodigo()).size()));
        BotaoPadrao btnMovimentacao = new BotaoPadrao("Ver movimentação", BotaoPadrao.Estilo.NEUTRO);
        btnMovimentacao.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                new DialogoMovimentacaoVaga(janela, vaga).setVisible(true);
            }
        });
        detalhes.adicionarLinha(btnMovimentacao);
        detalhes.finalizar();
        trocarDetalhes(detalhes);
    }

    private void adicionarDado(Formulario painel, String rotulo, String valor) {
        JPanel dado = new JPanel(new BorderLayout());
        dado.setOpaque(false);
        dado.add(Tema.rotulo(rotulo), BorderLayout.NORTH);
        JLabel lblValor = new JLabel(valor);
        lblValor.setFont(lblValor.getFont().deriveFont(Font.BOLD, 14f));
        lblValor.setToolTipText(valor);
        dado.add(lblValor, BorderLayout.CENTER);
        painel.adicionarLinha(dado);
    }

    private void trocarDetalhes(JPanel novo) {
        painelDetalhes.removeAll();
        painelDetalhes.add(novo, BorderLayout.CENTER);
        painelDetalhes.revalidate();
        painelDetalhes.repaint();
    }

    public JFrame getJanela() {
        return janela;
    }
}
