package model;

import java.math.BigDecimal;

/** Parâmetros demonstrativos definidos pelo administrador. */
public class Configuracao {

    private final String nomeEstacionamento;
    private final BigDecimal valorPrimeiraHora;
    private final BigDecimal valorHoraAdicional;
    private final int toleranciaMinutos;
    private final BigDecimal taxaTicketPerdido;
    private final String estacionamentoAlternativo;

    public Configuracao(String nomeEstacionamento, BigDecimal valorPrimeiraHora, BigDecimal valorHoraAdicional,
            int toleranciaMinutos, BigDecimal taxaTicketPerdido, String estacionamentoAlternativo) {
        this.nomeEstacionamento = nomeEstacionamento;
        this.valorPrimeiraHora = valorPrimeiraHora;
        this.valorHoraAdicional = valorHoraAdicional;
        this.toleranciaMinutos = toleranciaMinutos;
        this.taxaTicketPerdido = taxaTicketPerdido;
        this.estacionamentoAlternativo = estacionamentoAlternativo;
    }

    public static Configuracao padrao() {
        return new Configuracao("ParkControl Estacionamento", new BigDecimal("10.00"), new BigDecimal("5.00"), 10,
                new BigDecimal("30.00"), "Estacionamento Modelo - Rua Fictícia, 100");
    }

    public String getNomeEstacionamento() {
        return nomeEstacionamento;
    }

    public BigDecimal getValorPrimeiraHora() {
        return valorPrimeiraHora;
    }

    public BigDecimal getValorHoraAdicional() {
        return valorHoraAdicional;
    }

    public int getToleranciaMinutos() {
        return toleranciaMinutos;
    }

    public BigDecimal getTaxaTicketPerdido() {
        return taxaTicketPerdido;
    }

    public String getEstacionamentoAlternativo() {
        return estacionamentoAlternativo;
    }
}
