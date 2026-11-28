package exception;

/** Tentativa de entrada quando não há nenhuma vaga livre. */
public class EstacionamentoLotadoException extends VagaIndisponivelException {

    private static final long serialVersionUID = 1L;

    public EstacionamentoLotadoException(String mensagem) {
        super(mensagem);
    }
}
