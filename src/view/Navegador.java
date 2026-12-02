package view;

import javax.swing.JFrame;

import servico.Sistema;
import view.componentes.Mensagens;
import view.componentes.ItemTela;

/** Troca de janelas. Cada tela é recriada ao abrir, sempre com dados atualizados. */
public final class Navegador {

    private Navegador() {
    }

    public static void abrir(JFrame atual, ItemTela tela) {
        trocar(atual, criarJanela(tela));
    }

    /** Abre a tela de movimentações pronta para registrar entrada na vaga. */
    public static void abrirEntrada(JFrame atual, String codigoVaga) {
        TelaMovimentacoes janela = new TelaMovimentacoes();
        janela.prepararEntrada(codigoVaga);
        trocar(atual, janela.getJanela());
    }

    /** Abre a tela de movimentações com a ocupação do veículo já localizada. */
    public static void abrirSaida(JFrame atual, String placa) {
        TelaMovimentacoes janela = new TelaMovimentacoes();
        trocar(atual, janela.getJanela());
        janela.prepararSaida(placa);
    }

    /** Abre as configurações e recarrega a tela atual, pois os dados podem ter mudado. */
    public static void abrirConfiguracoes(JFrame atual, ItemTela tela) {
        new DialogoConfiguracoes(atual).setVisible(true);
        abrir(atual, tela);
    }

    public static void sair(JFrame atual) {
        if (Mensagens.confirmar(atual, "Deseja sair do sistema?")) {
            Sistema.autenticacao().sair();
            TelaLogin login = new TelaLogin();
            login.getJanela().setVisible(true);
            atual.dispose();
        }
    }

    private static JFrame criarJanela(ItemTela tela) {
        switch (tela) {
        case VAGAS:
            return new TelaVagas().getJanela();
        case MOVIMENTACOES:
            return new TelaMovimentacoes().getJanela();
        case CLIENTES:
            return new TelaClientes().getJanela();
        case RELATORIOS:
            return new TelaRelatorios().getJanela();
        default:
            return new TelaPrincipal().getJanela();
        }
    }

    /** Mostra a nova janela na mesma posição e tamanho da anterior. */
    private static void trocar(JFrame atual, JFrame nova) {
        nova.setBounds(atual.getBounds());
        nova.setExtendedState(atual.getExtendedState());
        nova.setVisible(true);
        atual.dispose();
    }
}
