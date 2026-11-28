package exception;

/** Tentativa de ocupar uma vaga ocupada ou inexistente. */
public class VagaIndisponivelException extends ParkControlException {

    private static final long serialVersionUID = 1L;

    public VagaIndisponivelException(String mensagem) {
        super(mensagem);
    }
}
