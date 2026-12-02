package servico;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import excecao.ExcecaoDadosInvalidos;
import excecao.ExcecaoEstacionamentoLotado;
import excecao.ExcecaoMovimentacaoNaoEncontrada;
import excecao.ExcecaoRegistroEmUso;
import excecao.ExcecaoVagaIndisponivel;
import excecao.ExcecaoVeiculoJaEstacionado;
import modelo.Cliente;
import modelo.Configuracao;
import modelo.Movimentacao;
import modelo.Recibo;
import modelo.SituacaoVaga;
import modelo.Ticket;
import modelo.TipoOperacao;
import modelo.Vaga;
import modelo.Veiculo;
import repositorio.BaseDados;
import util.Formatador;

/** Vagas, entradas, saídas e tickets (RF03 e RF04). */
public class ServicoEstacionamento {

    private final BaseDados dados;

    public ServicoEstacionamento(BaseDados dados) {
        this.dados = dados;
    }

    // ------------------------------------------------------------------ vagas

    public List<Vaga> listarVagas() {
        return new ArrayList<>(dados.getVagas().values());
    }

    public List<Vaga> listarVagasLivres() {
        List<Vaga> livres = new ArrayList<>();
        for (Vaga vaga : listarVagas()) {
            if (vaga.estaLivre()) {
                livres.add(vaga);
            }
        }
        return livres;
    }

    public Vaga consultarVaga(String codigo) {
        return dados.getVagas().get(codigo);
    }

    /** Primeira vaga livre. RN05: com o estacionamento lotado, a entrada é bloqueada. */
    public Vaga buscarVagaDisponivel() throws ExcecaoEstacionamentoLotado {
        List<Vaga> livres = listarVagasLivres();
        if (livres.isEmpty()) {
            throw new ExcecaoEstacionamentoLotado("Estacionamento cheio: não há vagas livres.");
        }
        return livres.get(0);
    }

    // ---------------------------------------------------------------- entrada

    /** Registra a entrada do veículo na vaga escolhida. */
    public Ticket registrarEntrada(Veiculo veiculo, String codigoVaga)
            throws ExcecaoDadosInvalidos, ExcecaoVagaIndisponivel, ExcecaoVeiculoJaEstacionado,
            ExcecaoRegistroEmUso {
        String placa = ServicoValidacao.exigirPlaca(veiculo.getPlaca());
        verificarPlacaNaoEstacionada(placa);
        buscarVagaDisponivel();
        // A vaga é conferida antes de gravar o veículo, para que um erro não deixe a operação pela metade.
        Vaga vaga = exigirVagaLivre(dados, codigoVaga);

        Veiculo salvo = ServicoCliente.gravarVeiculo(dados, veiculo);
        Cliente cliente = dados.getClientes().get(salvo.getCpfCliente());

        LocalDateTime entrada = agora();
        Movimentacao movimentacao = new Movimentacao(gerarNumeroTicket(dados, entrada), placa, salvo.getModelo(),
                cliente.getCpf(), cliente.getNome(), vaga.getCodigo(), entrada, null, null, false);
        dados.getMovimentacoes().put(movimentacao.getNumeroTicket(), movimentacao);
        dados.getVagas().put(vaga.getCodigo(), vaga.comSituacao(SituacaoVaga.OCUPADA));
        dados.registrarHistorico(TipoOperacao.ENTRADA, movimentacao.getNumeroTicket(),
                "Placa " + placa + ", vaga " + vaga.getCodigo());
        return gerarTicket(movimentacao);
    }

    /** RN03: a mesma placa não pode ter duas movimentações ativas. */
    private void verificarPlacaNaoEstacionada(String placa) throws ExcecaoVeiculoJaEstacionado {
        Movimentacao ativa = dados.buscarAtivaPorPlaca(placa);
        if (ativa != null) {
            throw new ExcecaoVeiculoJaEstacionado(ativa);
        }
    }

    /** RN01: a vaga precisa existir e estar livre. */
    private Vaga exigirVagaLivre(BaseDados base, String codigo)
            throws ExcecaoDadosInvalidos, ExcecaoVagaIndisponivel {
        ServicoValidacao.exigirTexto(codigo, "Vaga");
        Vaga vaga = base.getVagas().get(codigo);
        if (vaga == null) {
            throw new ExcecaoVagaIndisponivel("A vaga " + codigo + " não existe.");
        }
        if (!vaga.estaLivre()) {
            throw new ExcecaoVagaIndisponivel("A vaga " + codigo + " está ocupada. Selecione outra vaga.");
        }
        return vaga;
    }

    private String gerarNumeroTicket(BaseDados base, LocalDateTime momento) {
        int maior = 0;
        for (String numero : base.getMovimentacoes().keySet()) {
            String sequencia = numero.substring(numero.indexOf('-') + 1);
            try {
                maior = Math.max(maior, Integer.parseInt(sequencia));
            } catch (NumberFormatException e) {
                // Número fora do padrão "T...-0001": não entra na sequência.
            }
        }
        return String.format("T%s-%04d", momento.format(DateTimeFormatter.ofPattern("yyyyMMdd")), maior + 1);
    }

    public Ticket gerarTicket(Movimentacao movimentacao) {
        return new Ticket(getConfiguracao().getNomeEstacionamento(), movimentacao);
    }

    // ------------------------------------------------------------------ saída

    public Movimentacao buscarMovimentacaoAtiva(String placaOuTicket)
            throws ExcecaoDadosInvalidos, ExcecaoMovimentacaoNaoEncontrada {
        String texto = ServicoValidacao.exigirTexto(placaOuTicket, "Placa ou ticket").toUpperCase(Locale.ROOT);
        Movimentacao porTicket = dados.getMovimentacoes().get(texto);
        if (porTicket != null && !porTicket.estaAtiva()) {
            throw new ExcecaoMovimentacaoNaoEncontrada("O ticket " + texto + " já foi encerrado em "
                    + Formatador.dataHora(porTicket.getSaida()) + ".");
        }
        if (porTicket != null) {
            return porTicket;
        }
        return buscarMovimentacaoAtivaPorPlaca(texto);
    }

    private Movimentacao buscarMovimentacaoAtivaPorPlaca(String placa) throws ExcecaoMovimentacaoNaoEncontrada {
        Movimentacao porPlaca = dados.buscarAtivaPorPlaca(ServicoValidacao.normalizarPlaca(placa));
        if (porPlaca == null) {
            throw new ExcecaoMovimentacaoNaoEncontrada("Nenhuma movimentação ativa foi encontrada para " + placa + ".");
        }
        return porPlaca;
    }

    /** Calcula a saída sem registrá-la, para o operador conferir antes de confirmar. */
    public Recibo simularSaida(Movimentacao movimentacao, LocalDateTime momento, boolean ticketPerdido)
            throws ExcecaoDadosInvalidos {
        if (momento.isBefore(movimentacao.getEntrada())) {
            throw new ExcecaoDadosInvalidos(
                    "O horário de saída é anterior ao de entrada. Confira o relógio do computador.");
        }
        long minutos = Duration.between(movimentacao.getEntrada(), momento).toMinutes();
        BigDecimal estadia = ServicoTarifa.calcularPermanencia(getConfiguracao(), minutos);
        BigDecimal taxa = ticketPerdido ? getConfiguracao().getTaxaTicketPerdido() : BigDecimal.ZERO;
        Movimentacao encerrada = movimentacao.encerrar(momento, estadia.add(taxa), ticketPerdido);
        return new Recibo(getConfiguracao().getNomeEstacionamento(), encerrada, minutos, estadia, taxa);
    }

    public Recibo registrarSaida(String placaOuTicket, LocalDateTime momento)
            throws ExcecaoDadosInvalidos, ExcecaoMovimentacaoNaoEncontrada {
        Recibo recibo = simularSaida(buscarMovimentacaoAtiva(placaOuTicket), momento, false);
        concluirSaida(recibo);
        return recibo;
    }

    /** RN08: localiza pela placa e exige a confirmação do CPF do cliente. */
    public Recibo registrarTicketPerdido(String placa, String cpfConfirmado, LocalDateTime momento)
            throws ExcecaoDadosInvalidos, ExcecaoMovimentacaoNaoEncontrada {
        Movimentacao ativa = buscarMovimentacaoAtivaPorPlaca(ServicoValidacao.exigirPlaca(placa));
        String cpf = ServicoValidacao.exigirCpf(cpfConfirmado);
        if (!cpf.equals(ativa.getCpfCliente())) {
            throw new ExcecaoDadosInvalidos("O CPF informado não corresponde ao cliente desta movimentação.");
        }
        Recibo recibo = simularSaida(ativa, momento, true);
        concluirSaida(recibo);
        return recibo;
    }

    /** RN04: encerra a movimentação e libera a vaga na mesma gravação. */
    private void concluirSaida(Recibo recibo) {
        Movimentacao encerrada = recibo.getMovimentacao();
        String descricao = "Placa " + encerrada.getPlaca() + ", vaga " + encerrada.getCodigoVaga();
        dados.getMovimentacoes().put(encerrada.getNumeroTicket(), encerrada);
        Vaga vaga = dados.getVagas().get(encerrada.getCodigoVaga());
        dados.getVagas().put(vaga.getCodigo(), vaga.comSituacao(SituacaoVaga.LIVRE));
        if (encerrada.isTicketPerdido()) {
            dados.registrarHistorico(TipoOperacao.TICKET_PERDIDO, encerrada.getNumeroTicket(), descricao);
        }
        dados.registrarHistorico(TipoOperacao.SAIDA, encerrada.getNumeroTicket(), descricao);
    }

    // -------------------------------------------------------------- consultas

    public List<Movimentacao> listarAtivas() {
        return dados.listarAtivas();
    }

    /** Movimentação ativa que ocupa a vaga, ou null se a vaga estiver livre. */
    public Movimentacao buscarOcupacao(String codigoVaga) {
        for (Movimentacao ativa : listarAtivas()) {
            if (ativa.getCodigoVaga().equals(codigoVaga)) {
                return ativa;
            }
        }
        return null;
    }

    /** Todas as movimentações da vaga, da entrada mais antiga para a mais recente. */
    public List<Movimentacao> listarMovimentacoesDaVaga(String codigoVaga) {
        List<Movimentacao> encontradas = new ArrayList<>();
        for (Movimentacao m : dados.getMovimentacoes().values()) {
            if (m.getCodigoVaga().equals(codigoVaga)) {
                encontradas.add(m);
            }
        }
        ordenarPorEntrada(encontradas, true);
        return encontradas;
    }

    /**
     * Ordena pela data de entrada com o método da bolha: compara vizinhos e troca os que estão fora de ordem.
     *
     * @param maisAntigaPrimeiro true para ordem crescente; false para começar pela mais recente
     */
    public static void ordenarPorEntrada(List<Movimentacao> lista, boolean maisAntigaPrimeiro) {
        for (int i = 0; i < lista.size() - 1; i++) {
            for (int j = 0; j < lista.size() - 1 - i; j++) {
                Movimentacao atual = lista.get(j);
                Movimentacao proxima = lista.get(j + 1);
                boolean foraDeOrdem;
                if (maisAntigaPrimeiro) {
                    foraDeOrdem = atual.getEntrada().isAfter(proxima.getEntrada());
                } else {
                    foraDeOrdem = atual.getEntrada().isBefore(proxima.getEntrada());
                }
                if (foraDeOrdem) {
                    lista.set(j, proxima);
                    lista.set(j + 1, atual);
                }
            }
        }
    }

    /** Minutos que o veículo ficou na vaga; se ainda estiver nela, conta até agora. */
    public static long minutosDePermanencia(Movimentacao m) {
        LocalDateTime fim = m.estaAtiva() ? agora() : m.getSaida();
        return Math.max(0, Duration.between(m.getEntrada(), fim).toMinutes());
    }

    // ----------------------------------------------------------- configuração

    public Configuracao getConfiguracao() {
        return dados.getConfiguracao();
    }

    public void salvarConfiguracao(Configuracao configuracao) throws ExcecaoDadosInvalidos {
        ServicoValidacao.exigirTexto(configuracao.getNomeEstacionamento(), "Nome do estacionamento");
        if (configuracao.getValorPrimeiraHora().signum() < 0 || configuracao.getValorHoraAdicional().signum() < 0
                || configuracao.getTaxaTicketPerdido().signum() < 0 || configuracao.getToleranciaMinutos() < 0) {
            throw new ExcecaoDadosInvalidos("Os valores e a tolerância não podem ser negativos.");
        }
        dados.setConfiguracao(configuracao);
        dados.registrarHistorico(TipoOperacao.EDICAO, "CONFIG", "Configurações do estacionamento");
    }

    /** Horário atual sem frações de segundo, como aparece nos tickets e no histórico. */
    public static LocalDateTime agora() {
        return LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);
    }
}
