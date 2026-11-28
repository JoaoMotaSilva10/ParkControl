package model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Permanência de um veículo. Guarda também o nome do cliente e o modelo do
 * veículo, para o histórico continuar legível se o cadastro for excluído.
 */
public class Movimentacao {

    private final String numeroTicket;
    private final String placa;
    private final String modelo;
    private final String cpfCliente;
    private final String nomeCliente;
    private final String codigoVaga;
    private final LocalDateTime entrada;
    private final LocalDateTime previsaoSaida;
    private final LocalDateTime saida;
    private final BigDecimal valor;
    private final boolean ticketPerdido;

    public Movimentacao(String numeroTicket, String placa, String modelo, String cpfCliente, String nomeCliente,
            String codigoVaga, LocalDateTime entrada, LocalDateTime previsaoSaida, LocalDateTime saida,
            BigDecimal valor, boolean ticketPerdido) {
        this.numeroTicket = numeroTicket;
        this.placa = placa;
        this.modelo = modelo;
        this.cpfCliente = cpfCliente;
        this.nomeCliente = nomeCliente;
        this.codigoVaga = codigoVaga;
        this.entrada = entrada;
        this.previsaoSaida = previsaoSaida;
        this.saida = saida;
        this.valor = valor;
        this.ticketPerdido = ticketPerdido;
    }

    /** Cria uma cópia encerrada da movimentação. */
    public Movimentacao encerrar(LocalDateTime momento, BigDecimal valorPago, boolean perdeuTicket) {
        return new Movimentacao(numeroTicket, placa, modelo, cpfCliente, nomeCliente, codigoVaga, entrada,
                previsaoSaida, momento, valorPago, perdeuTicket);
    }

    /** Cria uma cópia com o nome do cliente e o modelo atualizados. */
    public Movimentacao comCadastro(String novoNome, String novoModelo) {
        return new Movimentacao(numeroTicket, placa, novoModelo, cpfCliente, novoNome, codigoVaga, entrada,
                previsaoSaida, saida, valor, ticketPerdido);
    }

    public boolean estaAtiva() {
        return saida == null;
    }

    public String getNumeroTicket() {
        return numeroTicket;
    }

    public String getPlaca() {
        return placa;
    }

    public String getModelo() {
        return modelo;
    }

    public String getCpfCliente() {
        return cpfCliente;
    }

    public String getNomeCliente() {
        return nomeCliente;
    }

    public String getCodigoVaga() {
        return codigoVaga;
    }

    public LocalDateTime getEntrada() {
        return entrada;
    }

    /** Pode ser nula quando o cliente não informou previsão. */
    public LocalDateTime getPrevisaoSaida() {
        return previsaoSaida;
    }

    /** Nula enquanto o veículo estiver estacionado. */
    public LocalDateTime getSaida() {
        return saida;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public boolean isTicketPerdido() {
        return ticketPerdido;
    }
}
