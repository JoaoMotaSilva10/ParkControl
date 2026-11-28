package exception;

/** Placa ou ticket sem movimentação ativa. */
public class MovimentacaoNaoEncontradaException extends ParkControlException {

    private static final long serialVersionUID = 1L;

    public MovimentacaoNaoEncontradaException(String mensagem) {
        super(mensagem);
    }
}
