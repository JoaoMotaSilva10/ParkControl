package modelo;

import java.math.BigDecimal;

/** Parâmetros demonstrativos definidos pelo administrador. */
public class Configuracao {

    private final String nomeEstacionamento;
    private final BigDecimal valorPrimeiraHora;
    private final BigDecimal valorHoraAdicional;
    private final int toleranciaMinutos;
    private final BigDecimal taxaTicketPerdido;

    public Configuracao(String nomeEstacionamento, BigDecimal valorPrimeiraHora, BigDecimal valorHoraAdicional,
            int toleranciaMinutos, BigDecimal taxaTicketPerdido) {
        this.nomeEstacionamento = nomeEstacionamento;
        this.valorPrimeiraHora = valorPrimeiraHora;
        this.valorHoraAdicional = valorHoraAdicional;
        this.toleranciaMinutos = toleranciaMinutos;
        this.taxaTicketPerdido = taxaTicketPerdido;
    }

    public static Configuracao padrao() {
        return new Configuracao("ParkControl Estacionamento", new BigDecimal("10.00"), new BigDecimal("5.00"), 10,
                new BigDecimal("30.00"));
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
}
