package excecao;

/** Tentativa de entrada quando não há nenhuma vaga livre. */
public class ExcecaoEstacionamentoLotado extends ExcecaoVagaIndisponivel {

    private static final long serialVersionUID = 1L;

    public ExcecaoEstacionamentoLotado(String mensagem) {
        super(mensagem);
    }
}
