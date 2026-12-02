package excecao;

/** Registro que não pode ser alterado ou excluído por ter movimentação ativa. */
public class ExcecaoRegistroEmUso extends ExcecaoParkControl {

    private static final long serialVersionUID = 1L;

    public ExcecaoRegistroEmUso(String mensagem) {
        super(mensagem);
    }
}
