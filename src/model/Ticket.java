package model;

import util.Formatador;

/** Comprovante demonstrativo de entrada. */
public class Ticket {

    private final String nomeEstacionamento;
    private final Movimentacao movimentacao;

    public Ticket(String nomeEstacionamento, Movimentacao movimentacao) {
        this.nomeEstacionamento = nomeEstacionamento;
        this.movimentacao = movimentacao;
    }

    public String getNumero() {
        return movimentacao.getNumeroTicket();
    }

    public Movimentacao getMovimentacao() {
        return movimentacao;
    }

    public String gerarTexto() {
        return nomeEstacionamento + "\n"
                + "TICKET DE ENTRADA (demonstrativo)\n"
                + "----------------------------------------\n"
                + "Ticket:   " + getNumero() + "\n"
                + "Placa:    " + movimentacao.getPlaca() + "\n"
                + "Cliente:  " + movimentacao.getNomeCliente() + "\n"
                + "Vaga:     " + movimentacao.getCodigoVaga() + "\n"
                + "Entrada:  " + Formatador.dataHora(movimentacao.getEntrada()) + "\n"
                + "Previsão: " + Formatador.dataHora(movimentacao.getPrevisaoSaida()) + "\n"
                + "----------------------------------------\n"
                + "Apresente este comprovante na saída.\n"
                + "QR Code fictício - não escaneável.\n";
    }
}
