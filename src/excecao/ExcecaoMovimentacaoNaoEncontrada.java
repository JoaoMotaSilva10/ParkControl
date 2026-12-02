package excecao;

/** Placa ou ticket sem movimentação ativa. */
public class ExcecaoMovimentacaoNaoEncontrada extends ExcecaoParkControl {

    private static final long serialVersionUID = 1L;

    public ExcecaoMovimentacaoNaoEncontrada(String mensagem) {
        super(mensagem);
    }
}
