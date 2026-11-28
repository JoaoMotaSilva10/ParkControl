package exception;

/** Classe base das exceções previstas no sistema. */
public class ParkControlException extends Exception {

    private static final long serialVersionUID = 1L;

    public ParkControlException(String mensagem) {
        super(mensagem);
    }
}
