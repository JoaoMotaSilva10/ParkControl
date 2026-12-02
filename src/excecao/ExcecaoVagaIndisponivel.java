package excecao;

/** Tentativa de ocupar uma vaga ocupada ou inexistente. */
public class ExcecaoVagaIndisponivel extends ExcecaoParkControl {

    private static final long serialVersionUID = 1L;

    public ExcecaoVagaIndisponivel(String mensagem) {
        super(mensagem);
    }
}
