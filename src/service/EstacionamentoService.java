package service;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import exception.ArquivoDadosException;
import exception.DadosInvalidosException;
import exception.EstacionamentoLotadoException;
import exception.MovimentacaoNaoEncontradaException;
import exception.RegistroEmUsoException;
import exception.VagaIndisponivelException;
import exception.VeiculoJaEstacionadoException;
import model.Cliente;
import model.Configuracao;
import model.Movimentacao;
import model.Recibo;
import model.StatusVaga;
import model.Ticket;
import model.TipoOperacao;
import model.Vaga;
import model.Veiculo;
import repository.ArquivoRepository;
import repository.BaseDados;
import util.Formatador;

/** Vagas, entradas, saídas e tickets (RF03 e RF04). */
public class EstacionamentoService {

    private final ArquivoRepository repositorio;

    public EstacionamentoService(ArquivoRepository repositorio) {
        this.repositorio = repositorio;
    }

    // ------------------------------------------------------------------ vagas

    public List<Vaga> listarVagas() {
        return new ArrayList<>(repositorio.getDados().getVagas().values());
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
        return repositorio.getDados().getVagas().get(codigo);
    }

    /** Primeira vaga livre. RN05: avisa quando o estacionamento está lotado. */
    public Vaga buscarVagaDisponivel() throws EstacionamentoLotadoException {
        List<Vaga> livres = listarVagasLivres();
        if (livres.isEmpty()) {
            throw new EstacionamentoLotadoException(montarMensagemLotacao());
        }
        return livres.get(0);
    }

    // ---------------------------------------------------------------- entrada

    /** Registra a entrada do veículo na vaga escolhida. */
    public Ticket registrarEntrada(Veiculo veiculo, String codigoVaga)
            throws DadosInvalidosException, VagaIndisponivelException, VeiculoJaEstacionadoException,
            RegistroEmUsoException, ArquivoDadosException {
        String placa = ValidacaoService.exigirPlaca(veiculo.getPlaca());
        verificarPlacaNaoEstacionada(placa);
        buscarVagaDisponivel();

        BaseDados nova = repositorio.iniciarAlteracao();
        Veiculo salvo = ClienteService.gravarVeiculo(nova, veiculo);
        Cliente cliente = nova.getClientes().get(salvo.getCpfCliente());
        Vaga vaga = exigirVagaLivre(nova, codigoVaga);

        LocalDateTime entrada = agora();
        Movimentacao movimentacao = new Movimentacao(gerarNumeroTicket(nova, entrada), placa, salvo.getModelo(),
                cliente.getCpf(), cliente.getNome(), vaga.getCodigo(), entrada, null, null, false);
        nova.getMovimentacoes().put(movimentacao.getNumeroTicket(), movimentacao);
        nova.getVagas().put(vaga.getCodigo(), vaga.comStatus(StatusVaga.OCUPADA));
        nova.registrarHistorico(TipoOperacao.ENTRADA, movimentacao.getNumeroTicket(),
                "Placa " + placa + ", vaga " + vaga.getCodigo());
        repositorio.confirmar(nova);
        return gerarTicket(movimentacao);
    }

    /** RN03: a mesma placa não pode ter duas movimentações ativas. */
    private void verificarPlacaNaoEstacionada(String placa) throws VeiculoJaEstacionadoException {
        Movimentacao ativa = repositorio.getDados().buscarAtivaPorPlaca(placa);
        if (ativa != null) {
            throw new VeiculoJaEstacionadoException(ativa);
        }
    }

    /** RN01: a vaga precisa existir e estar livre. */
    private Vaga exigirVagaLivre(BaseDados base, String codigo)
            throws DadosInvalidosException, VagaIndisponivelException {
        ValidacaoService.exigirTexto(codigo, "Vaga");
        Vaga vaga = base.getVagas().get(codigo);
        if (vaga == null) {
            throw new VagaIndisponivelException("A vaga " + codigo + " não existe.");
        }
        if (!vaga.estaLivre()) {
            throw new VagaIndisponivelException("A vaga " + codigo + " está ocupada. Selecione outra vaga.");
        }
        return vaga;
    }

    private String gerarNumeroTicket(BaseDados base, LocalDateTime momento) {
        int maior = 0;
        for (String numero : base.getMovimentacoes().keySet()) {
            String sequencia = numero.substring(numero.indexOf('-') + 1);
            if (sequencia.matches("\\d{1,9}")) {
                maior = Math.max(maior, Integer.parseInt(sequencia));
            }
        }
        return String.format("T%s-%04d", momento.format(DateTimeFormatter.ofPattern("yyyyMMdd")), maior + 1);
    }

    public Ticket gerarTicket(Movimentacao movimentacao) {
        return new Ticket(getConfiguracao().getNomeEstacionamento(), movimentacao);
    }

    // ------------------------------------------------------------------ saída

    public Movimentacao buscarMovimentacaoAtiva(String placaOuTicket)
            throws DadosInvalidosException, MovimentacaoNaoEncontradaException {
        String texto = ValidacaoService.exigirTexto(placaOuTicket, "Placa ou ticket").toUpperCase(Locale.ROOT);
        Movimentacao porTicket = repositorio.getDados().getMovimentacoes().get(texto);
        if (porTicket != null && !porTicket.estaAtiva()) {
            throw new MovimentacaoNaoEncontradaException("O ticket " + texto + " já foi encerrado em "
                    + Formatador.dataHora(porTicket.getSaida()) + ".");
        }
        if (porTicket != null) {
            return porTicket;
        }
        return buscarMovimentacaoAtivaPorPlaca(texto);
    }

    private Movimentacao buscarMovimentacaoAtivaPorPlaca(String placa) throws MovimentacaoNaoEncontradaException {
        Movimentacao porPlaca = repositorio.getDados().buscarAtivaPorPlaca(ValidacaoService.normalizarPlaca(placa));
        if (porPlaca == null) {
            throw new MovimentacaoNaoEncontradaException("Nenhuma movimentação ativa foi encontrada para " + placa + ".");
        }
        return porPlaca;
    }

    /** Calcula a saída sem registrá-la, para o operador conferir antes de confirmar. */
    public Recibo simularSaida(Movimentacao movimentacao, LocalDateTime momento, boolean ticketPerdido)
            throws DadosInvalidosException {
        if (momento.isBefore(movimentacao.getEntrada())) {
            throw new DadosInvalidosException(
                    "O horário de saída é anterior ao de entrada. Confira o relógio do computador.");
        }
        long minutos = Duration.between(movimentacao.getEntrada(), momento).toMinutes();
        BigDecimal estadia = TarifaService.calcularPermanencia(getConfiguracao(), minutos);
        BigDecimal taxa = ticketPerdido ? getConfiguracao().getTaxaTicketPerdido() : BigDecimal.ZERO;
        Movimentacao encerrada = movimentacao.encerrar(momento, estadia.add(taxa), ticketPerdido);
        return new Recibo(getConfiguracao().getNomeEstacionamento(), encerrada, minutos, estadia, taxa);
    }

    public Recibo registrarSaida(String placaOuTicket, LocalDateTime momento)
            throws DadosInvalidosException, MovimentacaoNaoEncontradaException, ArquivoDadosException {
        Recibo recibo = simularSaida(buscarMovimentacaoAtiva(placaOuTicket), momento, false);
        concluirSaida(recibo);
        return recibo;
    }

    /** RN08: localiza pela placa e exige a confirmação do CPF do cliente. */
    public Recibo registrarTicketPerdido(String placa, String cpfConfirmado, LocalDateTime momento)
            throws DadosInvalidosException, MovimentacaoNaoEncontradaException, ArquivoDadosException {
        Movimentacao ativa = buscarMovimentacaoAtivaPorPlaca(ValidacaoService.exigirPlaca(placa));
        String cpf = ValidacaoService.exigirCpf(cpfConfirmado);
        if (!cpf.equals(ativa.getCpfCliente())) {
            throw new DadosInvalidosException("O CPF informado não corresponde ao cliente desta movimentação.");
        }
        Recibo recibo = simularSaida(ativa, momento, true);
        concluirSaida(recibo);
        return recibo;
    }

    /** RN04: encerra a movimentação e libera a vaga na mesma gravação. */
    private void concluirSaida(Recibo recibo) throws ArquivoDadosException {
        Movimentacao encerrada = recibo.getMovimentacao();
        String descricao = "Placa " + encerrada.getPlaca() + ", vaga " + encerrada.getCodigoVaga();
        BaseDados nova = repositorio.iniciarAlteracao();
        nova.getMovimentacoes().put(encerrada.getNumeroTicket(), encerrada);
        Vaga vaga = nova.getVagas().get(encerrada.getCodigoVaga());
        nova.getVagas().put(vaga.getCodigo(), vaga.comStatus(StatusVaga.LIVRE));
        if (encerrada.isTicketPerdido()) {
            nova.registrarHistorico(TipoOperacao.TICKET_PERDIDO, encerrada.getNumeroTicket(), descricao);
        }
        nova.registrarHistorico(TipoOperacao.SAIDA, encerrada.getNumeroTicket(), descricao);
        repositorio.confirmar(nova);
    }

    // -------------------------------------------------------------- consultas

    public List<Movimentacao> listarAtivas() {
        return repositorio.getDados().listarAtivas();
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
        for (Movimentacao m : repositorio.getDados().getMovimentacoes().values()) {
            if (m.getCodigoVaga().equals(codigoVaga)) {
                encontradas.add(m);
            }
        }
        encontradas.sort((a, b) -> a.getEntrada().compareTo(b.getEntrada()));
        return encontradas;
    }

    /** Minutos que o veículo ficou na vaga; se ainda estiver nela, conta até agora. */
    public static long minutosDePermanencia(Movimentacao m) {
        LocalDateTime fim = m.estaAtiva() ? agora() : m.getSaida();
        return Math.max(0, Duration.between(m.getEntrada(), fim).toMinutes());
    }

    // ----------------------------------------------------------- lotação RN05

    public String montarMensagemLotacao() {
        StringBuilder mensagem = new StringBuilder("Estacionamento cheio: não há vagas livres.");
        String alternativa = getConfiguracao().getEstacionamentoAlternativo();
        if (!alternativa.isEmpty()) {
            mensagem.append("\nAlternativa próxima: ").append(alternativa);
        }
        return mensagem.toString();
    }

    // ----------------------------------------------------------- configuração

    public Configuracao getConfiguracao() {
        return repositorio.getDados().getConfiguracao();
    }

    public void salvarConfiguracao(Configuracao configuracao) throws DadosInvalidosException, ArquivoDadosException {
        ValidacaoService.exigirTexto(configuracao.getNomeEstacionamento(), "Nome do estacionamento");
        if (configuracao.getValorPrimeiraHora().signum() < 0 || configuracao.getValorHoraAdicional().signum() < 0
                || configuracao.getTaxaTicketPerdido().signum() < 0 || configuracao.getToleranciaMinutos() < 0) {
            throw new DadosInvalidosException("Os valores e a tolerância não podem ser negativos.");
        }
        BaseDados nova = repositorio.iniciarAlteracao();
        nova.setConfiguracao(configuracao);
        nova.registrarHistorico(TipoOperacao.EDICAO, "CONFIG", "Configurações do estacionamento");
        repositorio.confirmar(nova);
    }

    /** Horário atual sem frações de segundo, como é gravado nos arquivos. */
    public static LocalDateTime agora() {
        return LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);
    }
}
