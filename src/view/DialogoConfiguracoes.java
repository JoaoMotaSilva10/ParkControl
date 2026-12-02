package view;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.math.BigDecimal;
import java.math.RoundingMode;

import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JTextField;

import excecao.ExcecaoDadosInvalidos;
import excecao.ExcecaoParkControl;
import modelo.Configuracao;
import servico.Sistema;
import view.componentes.BotaoPadrao;
import view.componentes.Formulario;
import view.componentes.Mensagens;
import view.componentes.Tema;

/** Tarifas e ações de demonstração. */
public class DialogoConfiguracoes extends JDialog {

    private static final long serialVersionUID = 1L;

    private JTextField txtNome;
    private JTextField txtPrimeiraHora;
    private JTextField txtHoraAdicional;
    private JTextField txtTolerancia;
    private JTextField txtTaxaPerda;

    public DialogoConfiguracoes(JFrame pai) {
        super(pai, "Configurações", true);
        inicializar();
        preencher();
    }

    private void inicializar() {
        JPanel painel = new JPanel(new BorderLayout());
        painel.setBackground(Tema.SUPERFICIE);
        painel.setBorder(Tema.margem(20));
        setContentPane(painel);

        txtNome = Tema.campo(34);
        txtPrimeiraHora = Tema.campo(10);
        txtHoraAdicional = Tema.campo(10);
        txtTolerancia = Tema.campo(10);
        txtTaxaPerda = Tema.campo(10);

        Formulario formulario = new Formulario();
        formulario.adicionarCampo("Nome do estacionamento", txtNome);
        formulario.adicionarCampo("Valor da primeira hora (R$)", txtPrimeiraHora);
        formulario.adicionarCampo("Valor da hora adicional (R$)", txtHoraAdicional);
        formulario.adicionarCampo("Tolerância sem cobrança (minutos)", txtTolerancia);
        formulario.adicionarCampo("Taxa de ticket perdido (R$)", txtTaxaPerda);

        BotaoPadrao btnSalvar = new BotaoPadrao("Salvar configurações", BotaoPadrao.Estilo.SUCESSO);
        btnSalvar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                salvar();
            }
        });
        formulario.adicionarLinha(btnSalvar);

        formulario.adicionarLinha(Tema.titulo("Apoio à apresentação", 14));
        JPanel demonstracao = new JPanel(new GridLayout(1, 2, 8, 0));
        demonstracao.setOpaque(false);
        BotaoPadrao btnLotar = new BotaoPadrao("Simular lotação", BotaoPadrao.Estilo.NEUTRO);
        btnLotar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                simularLotacao();
            }
        });
        BotaoPadrao btnRestaurar = new BotaoPadrao("Restaurar dados", BotaoPadrao.Estilo.PERIGO);
        btnRestaurar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                restaurar();
            }
        });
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
    }

    private void salvar() {
        try {
            Sistema.estacionamento().salvarConfiguracao(new Configuracao(txtNome.getText().trim(),
                    lerValor(txtPrimeiraHora, "primeira hora"), lerValor(txtHoraAdicional, "hora adicional"),
                    lerTolerancia(), lerValor(txtTaxaPerda, "taxa de ticket perdido")));
            Mensagens.sucesso(this, "Configurações salvas.");
        } catch (ExcecaoDadosInvalidos e) {
            Mensagens.aviso(this, e.getMessage());
        }
    }

    private BigDecimal lerValor(JTextField campo, String nome) throws ExcecaoDadosInvalidos {
        String texto = campo.getText().trim().replace(',', '.');
        String mensagem = "Informe um valor válido para " + nome + ", por exemplo 10,00.";
        for (int i = 0; i < texto.length(); i++) {
            char c = texto.charAt(i);
            if ((c < '0' || c > '9') && c != '.') {
                throw new ExcecaoDadosInvalidos(mensagem);
            }
        }
        BigDecimal valor;
        try {
            valor = new BigDecimal(texto);
        } catch (NumberFormatException e) {
            throw new ExcecaoDadosInvalidos(mensagem);
        }
        if (valor.scale() > 2 || valor.compareTo(new BigDecimal("1000000")) >= 0) {
            throw new ExcecaoDadosInvalidos(mensagem);
        }
        return valor.setScale(2, RoundingMode.HALF_UP);
    }

    private int lerTolerancia() throws ExcecaoDadosInvalidos {
        String mensagem = "A tolerância deve ser um número inteiro de minutos.";
        int minutos;
        try {
            minutos = Integer.parseInt(txtTolerancia.getText().trim());
        } catch (NumberFormatException e) {
            throw new ExcecaoDadosInvalidos(mensagem);
        }
        if (minutos < 0 || minutos > 9999) {
            throw new ExcecaoDadosInvalidos(mensagem);
        }
        return minutos;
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
        } catch (ExcecaoParkControl e) {
            Mensagens.erro(this, e.getMessage());
        }
    }

    private void restaurar() {
        if (!Mensagens.confirmar(this, "Descartar as alterações e voltar aos dados de demonstração?")) {
            return;
        }
        Sistema.iniciar();
        preencher();
        Mensagens.sucesso(this, "Dados de demonstração restaurados.");
    }
}
