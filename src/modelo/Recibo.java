package modelo;

import java.math.BigDecimal;

import util.Formatador;

/** Comprovante demonstrativo de saída, com a composição do valor simulado. */
public class Recibo {

    private final String nomeEstacionamento;
    private final Movimentacao movimentacao;
    private final long minutos;
    private final BigDecimal valorPermanencia;
    private final BigDecimal taxaTicketPerdido;

    public Recibo(String nomeEstacionamento, Movimentacao movimentacao, long minutos, BigDecimal valorPermanencia,
            BigDecimal taxaTicketPerdido) {
        this.nomeEstacionamento = nomeEstacionamento;
        this.movimentacao = movimentacao;
        this.minutos = minutos;
        this.valorPermanencia = valorPermanencia;
        this.taxaTicketPerdido = taxaTicketPerdido;
    }

    public Movimentacao getMovimentacao() {
        return movimentacao;
    }

    public long getMinutos() {
        return minutos;
    }

    public BigDecimal getValorPermanencia() {
        return valorPermanencia;
    }

    public BigDecimal getTaxaTicketPerdido() {
        return taxaTicketPerdido;
    }

    public BigDecimal getTotal() {
        return valorPermanencia.add(taxaTicketPerdido);
    }

    public String gerarTexto() {
        StringBuffer texto = new StringBuffer();
        texto.append(nomeEstacionamento).append("\n");
        texto.append("RECIBO DE SAÍDA (valor simulado)\n");
        texto.append("----------------------------------------\n");
        texto.append("Ticket:      ").append(movimentacao.getNumeroTicket()).append("\n");
        texto.append("Placa:       ").append(movimentacao.getPlaca()).append("\n");
        texto.append("Cliente:     ").append(movimentacao.getNomeCliente()).append("\n");
        texto.append("Vaga:        ").append(movimentacao.getCodigoVaga()).append("\n");
        texto.append("Entrada:     ").append(Formatador.dataHora(movimentacao.getEntrada())).append("\n");
        texto.append("Saída:       ").append(Formatador.dataHora(movimentacao.getSaida())).append("\n");
        texto.append("Permanência: ").append(Formatador.duracao(minutos)).append("\n");
        texto.append("----------------------------------------\n");
        texto.append("Estadia:     ").append(Formatador.moeda(valorPermanencia)).append("\n");
        if (movimentacao.isTicketPerdido()) {
            texto.append("Taxa perda:  ").append(Formatador.moeda(taxaTicketPerdido)).append("\n");
        }
        texto.append("TOTAL:       ").append(Formatador.moeda(getTotal())).append("\n");
        return texto.toString();
    }
}
