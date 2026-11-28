package exception;

/** Registro que não pode ser alterado ou excluído por ter movimentação ativa. */
public class RegistroEmUsoException extends ParkControlException {

    private static final long serialVersionUID = 1L;

    public RegistroEmUsoException(String mensagem) {
        super(mensagem);
    }
}
