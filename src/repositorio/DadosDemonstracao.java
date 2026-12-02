package repositorio;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

import modelo.Cliente;
import modelo.Movimentacao;
import modelo.RegistroHistorico;
import modelo.SituacaoVaga;
import modelo.TipoOperacao;
import modelo.Veiculo;
import servico.ServicoTarifa;
import servico.ServicoValidacao;

/** Dados fictícios criados na primeira execução. Os horários são relativos ao momento atual. */
public final class DadosDemonstracao {

    private static final String[][] CLIENTES = {
            { "Ana Exemplo", "101202303" }, { "Bruno Modelo", "112213314" }, { "Carla Teste", "123224325" },
            { "Diego Fictício", "134235336" }, { "Elisa Amostra", "145246347" }, { "Fábio Demonstração", "156257358" },
            { "Gabriela Padrão", "167268369" }, { "Hugo Simulado", "178279370" } };

    private static final String[][] VEICULOS = {
            { "ABC1D23", "Onix", "Prata" }, { "DEF4567", "Gol", "Branco" }, { "GHI8J90", "HB20", "Azul" },
            { "JKL2M34", "Corolla", "Preto" }, { "MNO5678", "Uno", "Vermelho" }, { "PQR9S01", "Kicks", "Cinza" } };

    private final BaseDados base = new BaseDados();
    private final LocalDateTime agora = LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);
    private final List<Cliente> clientes = new ArrayList<>();
    private final List<Veiculo> veiculos = new ArrayList<>();

    private DadosDemonstracao() {
    }

    public static BaseDados criar() {
        DadosDemonstracao demonstracao = new DadosDemonstracao();
        demonstracao.base.criarVagasPadrao();
        demonstracao.criarCadastros();
        demonstracao.criarMovimentacoes();
        demonstracao.ordenarHistorico();
        return demonstracao.base;
    }

    /** Ordena o histórico por data e hora com o método da bolha. */
    private void ordenarHistorico() {
        List<RegistroHistorico> historico = base.getHistorico();
        for (int i = 0; i < historico.size() - 1; i++) {
            for (int j = 0; j < historico.size() - 1 - i; j++) {
                RegistroHistorico atual = historico.get(j);
                RegistroHistorico proximo = historico.get(j + 1);
                if (atual.getDataHora().isAfter(proximo.getDataHora())) {
                    historico.set(j, proximo);
                    historico.set(j + 1, atual);
                }
            }
        }
    }

    private void criarCadastros() {
        LocalDateTime momento = agora.minusDays(10);
        for (int i = 0; i < CLIENTES.length; i++) {
            String cpf = ServicoValidacao.completarCpf(CLIENTES[i][1]);
            Cliente cliente = new Cliente(CLIENTES[i][0], cpf, "1190000000" + i, "cliente" + (i + 1) + "@exemplo.com");
            clientes.add(cliente);
            base.getClientes().put(cpf, cliente);
            historico(momento.plusMinutes(i), TipoOperacao.CADASTRO, cpf, "Cliente " + cliente.getNome());
        }
        for (int i = 0; i < VEICULOS.length; i++) {
            Veiculo veiculo = new Veiculo(VEICULOS[i][0], VEICULOS[i][1], VEICULOS[i][2], clientes.get(i).getCpf());
            veiculos.add(veiculo);
            base.getVeiculos().put(veiculo.getPlaca(), veiculo);
            historico(momento.plusMinutes(20 + i), TipoOperacao.CADASTRO, veiculo.getPlaca(),
                    "Veículo " + veiculo.getModelo());
        }
    }

    private void criarMovimentacoes() {
        criarEncerrada(0, "A01", agora.minusDays(6), 95, false);
        criarEncerrada(1, "A02", agora.minusDays(5), 50, false);
        criarEncerrada(2, "A03", agora.minusDays(4), 180, false);
        criarEncerrada(3, "B01", agora.minusDays(4), 130, false);
        criarEncerrada(4, "B02", agora.minusDays(3), 70, true);
        criarEncerrada(5, "B03", agora.minusDays(2), 240, false);
        criarEncerrada(0, "A04", agora.minusDays(1), 35, false);
        criarEncerrada(1, "A05", agora.minusDays(1), 115, false);
        criarEncerrada(4, "B07", agora.minusMinutes(150), 85, false);
        criarEncerrada(5, "B08", agora.minusMinutes(140), 110, true);
        // Vagas com mais de um uso, para o histórico da vaga ter o que comparar
        criarEncerrada(3, "A01", agora.minusDays(2), 45, false);
        criarEncerrada(2, "A02", agora.minusMinutes(420), 60, false);
        criarEncerrada(3, "A02", agora.minusMinutes(300), 95, false);
        criarEncerrada(1, "B04", agora.minusMinutes(260), 150, false);
        criarAtiva(0, "A02", 125);
        criarAtiva(1, "A07", 80);
        criarAtiva(2, "B04", 45);
        criarAtiva(3, "B09", 15);
    }

    private void criarEncerrada(int indice, String vaga, LocalDateTime entrada, int minutos, boolean perdido) {
        Movimentacao aberta = abrir(indice, vaga, entrada);
        BigDecimal valor = ServicoTarifa.calcularPermanencia(base.getConfiguracao(), minutos);
        if (perdido) {
            valor = valor.add(base.getConfiguracao().getTaxaTicketPerdido());
        }
        LocalDateTime saida = entrada.plusMinutes(minutos);
        base.getMovimentacoes().put(aberta.getNumeroTicket(), aberta.encerrar(saida, valor, perdido));
        if (perdido) {
            historico(saida, TipoOperacao.TICKET_PERDIDO, aberta.getNumeroTicket(), "Placa " + aberta.getPlaca());
        }
        historico(saida, TipoOperacao.SAIDA, aberta.getNumeroTicket(),
                "Placa " + aberta.getPlaca() + ", vaga " + vaga);
    }

    private void criarAtiva(int indice, String vaga, int minutosAtras) {
        abrir(indice, vaga, agora.minusMinutes(minutosAtras));
        base.getVagas().put(vaga, base.getVagas().get(vaga).comSituacao(SituacaoVaga.OCUPADA));
    }

    private Movimentacao abrir(int indice, String vaga, LocalDateTime entrada) {
        Veiculo veiculo = veiculos.get(indice);
        Cliente cliente = clientes.get(indice);
        String numero = String.format("T%s-%04d", entrada.format(DateTimeFormatter.BASIC_ISO_DATE),
                base.getMovimentacoes().size() + 1);
        Movimentacao movimentacao = new Movimentacao(numero, veiculo.getPlaca(), veiculo.getModelo(),
                cliente.getCpf(), cliente.getNome(), vaga, entrada, null, null, false);
        base.getMovimentacoes().put(numero, movimentacao);
        historico(entrada, TipoOperacao.ENTRADA, numero, "Placa " + veiculo.getPlaca() + ", vaga " + vaga);
        return movimentacao;
    }

    private void historico(LocalDateTime momento, TipoOperacao tipo, String identificacao, String descricao) {
        base.getHistorico().add(new RegistroHistorico(momento, tipo, identificacao, descricao));
    }
}
