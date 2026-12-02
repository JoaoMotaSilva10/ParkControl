package modelo;

import java.math.BigDecimal;

/** Totais de um período, usados no painel e nos relatórios. */
public class ResumoPeriodo {

    private final int entradas;
    private final int saidas;
    private final int ticketsPerdidos;
    private final BigDecimal faturamento;

    public ResumoPeriodo(int entradas, int saidas, int ticketsPerdidos, BigDecimal faturamento) {
        this.entradas = entradas;
        this.saidas = saidas;
        this.ticketsPerdidos = ticketsPerdidos;
        this.faturamento = faturamento;
    }

    public int getEntradas() {
        return entradas;
    }

    public int getSaidas() {
        return saidas;
    }

    public int getTicketsPerdidos() {
        return ticketsPerdidos;
    }

    public BigDecimal getFaturamento() {
        return faturamento;
    }
}
