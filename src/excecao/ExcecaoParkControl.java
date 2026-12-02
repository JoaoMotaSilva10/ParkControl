package excecao;

/** Classe base das exceções previstas no sistema. */
public class ExcecaoParkControl extends Exception {

    private static final long serialVersionUID = 1L;

    public ExcecaoParkControl(String mensagem) {
        super(mensagem);
    }
}
