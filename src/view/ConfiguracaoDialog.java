package view;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Path;

import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JTextField;

import exception.ArquivoDadosException;
import exception.DadosInvalidosException;
import exception.ParkControlException;
import model.Configuracao;
import service.Sistema;
import view.componentes.BotaoPadrao;
import view.componentes.Formulario;
import view.componentes.Mensagens;
import view.componentes.Tema;

/** Tarifas, estacionamento alternativo e ações de demonstração. */
public class ConfiguracaoDialog extends JDialog {

    private static final long serialVersionUID = 1L;

    private JTextField txtNome;
    private JTextField txtPrimeiraHora;
    private JTextField txtHoraAdicional;
    private JTextField txtTolerancia;
    private JTextField txtTaxaPerda;
    private JTextField txtAlternativa;

    public ConfiguracaoDialog(JFrame pai) {
        super(pai, "Configurações", true);
        initialize();
        preencher();
    }

    private void initialize() {
        JPanel painel = new JPanel(new BorderLayout());
        painel.setBackground(Tema.SUPERFICIE);
        painel.setBorder(Tema.margem(20));
        setContentPane(painel);

        txtNome = Tema.campo(34);
        txtPrimeiraHora = Tema.campo(10);
        txtHoraAdicional = Tema.campo(10);
        txtTolerancia = Tema.campo(10);
        txtTaxaPerda = Tema.campo(10);
        txtAlternativa = Tema.campo(34);

        Formulario formulario = new Formulario();
        formulario.adicionarCampo("Nome do estacionamento", txtNome);
        formulario.adicionarCampo("Valor da primeira hora (R$)", txtPrimeiraHora);
        formulario.adicionarCampo("Valor da hora adicional (R$)", txtHoraAdicional);
        formulario.adicionarCampo("Tolerância sem cobrança (minutos)", txtTolerancia);
        formulario.adicionarCampo("Taxa de ticket perdido (R$)", txtTaxaPerda);
        formulario.adicionarCampo("Estacionamento alternativo (nome e endereço fictícios)", txtAlternativa);

        BotaoPadrao btnSalvar = new BotaoPadrao("Salvar configurações", BotaoPadrao.Estilo.SUCESSO);
        btnSalvar.addActionListener(e -> salvar());
        formulario.adicionarLinha(btnSalvar);

        formulario.adicionarLinha(Tema.titulo("Apoio à apresentação", 14));
        JPanel demonstracao = new JPanel(new GridLayout(1, 2, 8, 0));
        demonstracao.setOpaque(false);
        BotaoPadrao btnLotar = new BotaoPadrao("Simular lotação", BotaoPadrao.Estilo.NEUTRO);
        btnLotar.addActionListener(e -> simularLotacao());
        BotaoPadrao btnRestaurar = new BotaoPadrao("Restaurar dados", BotaoPadrao.Estilo.PERIGO);
        btnRestaurar.addActionListener(e -> restaurar());
        demonstracao.add(btnLotar);
        demonstracao.add(btnRestaurar);
        formulario.adicionarLinha(demonstracao);

        painel.add(formulario, BorderLayout.CENTER);
        pack();
        setResizable(false);
        setLocationRelativeTo(getOwner());
    }

    private void preencher() {
        Configuracao c = Sistema.estacionamento().getConfiguracao();
        txtNome.setText(c.getNomeEstacionamento());
        txtPrimeiraHora.setText(formatar(c.getValorPrimeiraHora()));
        txtHoraAdicional.setText(formatar(c.getValorHoraAdicional()));
        txtTolerancia.setText(String.valueOf(c.getToleranciaMinutos()));
        txtTaxaPerda.setText(formatar(c.getTaxaTicketPerdido()));
        txtAlternativa.setText(c.getEstacionamentoAlternativo());
    }

    private void salvar() {
        try {
            Sistema.estacionamento().salvarConfiguracao(new Configuracao(txtNome.getText().trim(),
                    lerValor(txtPrimeiraHora, "primeira hora"), lerValor(txtHoraAdicional, "hora adicional"),
                    lerTolerancia(), lerValor(txtTaxaPerda, "taxa de ticket perdido"),
                    txtAlternativa.getText().trim()));
            Mensagens.sucesso(this, "Configurações salvas.");
        } catch (DadosInvalidosException e) {
            Mensagens.aviso(this, e.getMessage());
        } catch (ArquivoDadosException e) {
            Mensagens.erro(this, e.getMessage());
        }
    }

    private BigDecimal lerValor(JTextField campo, String nome) throws DadosInvalidosException {
        String texto = campo.getText().trim().replace(',', '.');
        if (!texto.matches("\\d{1,6}(\\.\\d{1,2})?")) {
            throw new DadosInvalidosException("Informe um valor válido para " + nome + ", por exemplo 10,00.");
        }
        return new BigDecimal(texto).setScale(2, RoundingMode.HALF_UP);
    }

    private int lerTolerancia() throws DadosInvalidosException {
        String texto = txtTolerancia.getText().trim();
        if (!texto.matches("\\d{1,4}")) {
            throw new DadosInvalidosException("A tolerância deve ser um número inteiro de minutos.");
        }
        return Integer.parseInt(texto);
    }

    private String formatar(BigDecimal valor) {
        return valor.toPlainString().replace('.', ',');
    }

    private void simularLotacao() {
        if (!Mensagens.confirmar(this, "Ocupar todas as vagas livres com veículos fictícios?")) {
            return;
        }
        try {
            int ocupadas = Sistema.demonstracao().lotarEstacionamento();
            Mensagens.sucesso(this, ocupadas + " vaga(s) ocupada(s) para demonstração.");
        } catch (ParkControlException e) {
            Mensagens.erro(this, e.getMessage());
        }
    }

    private void restaurar() {
        if (!Mensagens.confirmar(this, "Substituir todos os dados pelos de demonstração?\n"
                + "Uma cópia dos dados atuais será guardada.")) {
            return;
        }
        try {
            Path backup = Sistema.demonstracao().restaurarDados();
            preencher();
            Mensagens.sucesso(this, "Dados restaurados. A cópia foi guardada em " + backup + ".");
        } catch (ArquivoDadosException e) {
            Mensagens.erro(this, e.getMessage());
        }
    }
}
