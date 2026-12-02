package view;

import javax.swing.JFrame;

import service.Sistema;
import view.componentes.Mensagens;
import view.componentes.Tela;

/** Troca de janelas. Cada tela é recriada ao abrir, sempre com dados atualizados. */
public final class Navegador {

    private Navegador() {
    }

    public static void abrir(JFrame atual, Tela tela) {
        trocar(atual, criarFrame(tela));
    }

    /** Abre a tela de movimentações pronta para registrar entrada na vaga. */
    public static void abrirEntrada(JFrame atual, String codigoVaga) {
        MovementWindow janela = new MovementWindow();
        janela.prepararEntrada(codigoVaga);
        trocar(atual, janela.getFrame());
    }

    /** Abre a tela de movimentações com a ocupação do veículo já localizada. */
    public static void abrirSaida(JFrame atual, String placa) {
        MovementWindow janela = new MovementWindow();
        trocar(atual, janela.getFrame());
        janela.prepararSaida(placa);
    }

    /** Abre as configurações e recarrega a tela atual, pois os dados podem ter mudado. */
    public static void abrirConfiguracoes(JFrame atual, Tela tela) {
        new ConfiguracaoDialog(atual).setVisible(true);
        abrir(atual, tela);
    }

    public static void sair(JFrame atual) {
        if (Mensagens.confirmar(atual, "Deseja sair do sistema?")) {
            Sistema.autenticacao().sair();
            LoginWindow login = new LoginWindow();
            login.getFrame().setVisible(true);
            atual.dispose();
        }
    }

    private static JFrame criarFrame(Tela tela) {
        switch (tela) {
        case VAGAS:
            return new ParkingWindow().getFrame();
        case MOVIMENTACOES:
            return new MovementWindow().getFrame();
        case CLIENTES:
            return new ClientsWindow().getFrame();
        case COLABORADORES:
            return new EmployeesWindow().getFrame();
        case RELATORIOS:
            return new ReportsWindow().getFrame();
        default:
            return new MainWindow().getFrame();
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
