package exception;

/** Erro ao carregar ou salvar os dados locais. */
public class ArquivoDadosException extends ParkControlException {

    private static final long serialVersionUID = 1L;

    public ArquivoDadosException(String mensagem) {
        super(mensagem);
    }

    public ArquivoDadosException(String mensagem, Throwable causa) {
        super(mensagem);
        initCause(causa);
    }
}
