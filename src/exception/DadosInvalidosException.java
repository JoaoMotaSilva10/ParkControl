package exception;

/** CPF, placa ou campos obrigatórios inválidos. */
public class DadosInvalidosException extends ParkControlException {

    private static final long serialVersionUID = 1L;

    public DadosInvalidosException(String mensagem) {
        super(mensagem);
    }
}
