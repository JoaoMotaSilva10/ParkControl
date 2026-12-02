package view;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

import modelo.Movimentacao;
import modelo.Vaga;
import servico.ServicoEstacionamento;
import servico.Sistema;
import util.Formatador;
import view.componentes.BotaoPadrao;
import view.componentes.Tabela;
import view.componentes.Tema;

/** Histórico de uso de uma vaga: quais veículos estacionaram nela, em ordem de chegada. */
public class DialogoMovimentacaoVaga extends JDialog {

    private static final long serialVersionUID = 1L;

    private final List<Movimentacao> movimentacoes;

    public DialogoMovimentacaoVaga(JFrame pai, Vaga vaga) {
        super(pai, "Movimentação da vaga " + vaga.getCodigo(), true);
        this.movimentacoes = Sistema.estacionamento().listarMovimentacoesDaVaga(vaga.getCodigo());
        inicializar(vaga);
    }

    private void inicializar(Vaga vaga) {
        JPanel painel = new JPanel(new BorderLayout(0, 14));
        painel.setBackground(Tema.SUPERFICIE);
        painel.setBorder(Tema.margem(20));
        setContentPane(painel);

        JPanel topo = new JPanel(new BorderLayout(0, 12));
        topo.setOpaque(false);
        topo.add(Tema.titulo("Vaga " + vaga.getCodigo() + " - corredor " + vaga.getCorredor(), 18),
                BorderLayout.NORTH);
        topo.add(criarResumo(), BorderLayout.CENTER);
        painel.add(topo, BorderLayout.NORTH);

        painel.add(criarTabela(), BorderLayout.CENTER);

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        botoes.setOpaque(false);
        BotaoPadrao btnFechar = new BotaoPadrao("Fechar", BotaoPadrao.Estilo.NEUTRO);
        btnFechar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });
        botoes.add(btnFechar);
        painel.add(botoes, BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(getOwner());
    }

    /** Destaques: quantos usos, quem chegou primeiro e quem ficou mais tempo. */
    private JPanel criarResumo() {
        JPanel resumo = new JPanel(new GridLayout(1, 3, 12, 0));
        resumo.setOpaque(false);
        resumo.add(criarDestaque("Usos registrados", String.valueOf(movimentacoes.size()), null));
        if (movimentacoes.isEmpty()) {
            resumo.add(criarDestaque("Primeira entrada", "-", null));
            resumo.add(criarDestaque("Maior permanência", "-", null));
            return resumo;
        }
        Movimentacao primeira = movimentacoes.get(0);
        Movimentacao maisLonga = primeira;
        for (Movimentacao m : movimentacoes) {
            if (ServicoEstacionamento.minutosDePermanencia(m) > ServicoEstacionamento.minutosDePermanencia(maisLonga)) {
                maisLonga = m;
            }
        }
        resumo.add(criarDestaque("Primeira entrada", Formatador.dataHora(primeira.getEntrada()),
                primeira.getPlaca() + " - " + primeira.getModelo()));
        resumo.add(criarDestaque("Maior permanência",
                Formatador.duracao(ServicoEstacionamento.minutosDePermanencia(maisLonga)),
                maisLonga.getPlaca() + " - " + maisLonga.getModelo()));
        return resumo;
    }

    private JPanel criarDestaque(String rotulo, String valor, String detalhe) {
        JPanel destaque = new JPanel(new BorderLayout(0, 2));
        destaque.setBackground(Tema.FUNDO);
        destaque.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Tema.BORDA),
                Tema.margem(10)));
        destaque.add(Tema.rotulo(rotulo), BorderLayout.NORTH);
        JLabel lblValor = Tema.titulo(valor, 16);
        destaque.add(lblValor, BorderLayout.CENTER);
        destaque.add(Tema.rotulo(detalhe == null ? " " : detalhe), BorderLayout.SOUTH);
        return destaque;
    }

    private JPanel criarTabela() {
        Tabela tabela = new Tabela("Ordem", "Placa", "Modelo", "Cliente", "Entrada", "Saída", "Permanência",
                "Valor");
        int ordem = 1;
        for (Movimentacao m : movimentacoes) {
            String valor = m.getValor() == null ? "-" : Formatador.moeda(m.getValor())
                    + (m.isTicketPerdido() ? " (ticket perdido)" : "");
            tabela.adicionar(ordem++ + "º", m.getPlaca(), m.getModelo(), m.getNomeCliente(),
                    Formatador.dataHora(m.getEntrada()),
                    m.estaAtiva() ? "Ainda na vaga" : Formatador.dataHora(m.getSaida()),
                    Formatador.duracao(ServicoEstacionamento.minutosDePermanencia(m)), valor);
        }
        tabela.larguras(55, 80, 110, 150, 125, 125, 95, 150);

        JScrollPane rolagem = new JScrollPane(tabela);
        rolagem.setBorder(BorderFactory.createLineBorder(Tema.BORDA));
        rolagem.setPreferredSize(new Dimension(900, 260));

        JPanel painel = new JPanel(new BorderLayout(0, 6));
        painel.setOpaque(false);
        painel.add(Tema.rotulo(movimentacoes.isEmpty() ? "Nenhuma movimentação registrada nesta vaga."
                : "Da entrada mais antiga para a mais recente"), BorderLayout.NORTH);
        painel.add(rolagem, BorderLayout.CENTER);
        return painel;
    }
}
