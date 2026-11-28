package exception;

import model.Movimentacao;

/** Tentativa de nova entrada para uma placa que já possui movimentação ativa. */
public class VeiculoJaEstacionadoException extends ParkControlException {

    private static final long serialVersionUID = 1L;

    private final transient Movimentacao movimentacao;

    public VeiculoJaEstacionadoException(Movimentacao movimentacao) {
        super("O veículo " + movimentacao.getPlaca() + " já está estacionado na vaga "
                + movimentacao.getCodigoVaga() + " (ticket " + movimentacao.getNumeroTicket() + ").");
        this.movimentacao = movimentacao;
    }

    /** Movimentação que já está em andamento para a placa. */
    public Movimentacao getMovimentacao() {
        return movimentacao;
    }
}
