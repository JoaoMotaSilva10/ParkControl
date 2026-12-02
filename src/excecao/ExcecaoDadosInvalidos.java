package excecao;

/** CPF, placa ou campos obrigatórios inválidos. */
public class ExcecaoDadosInvalidos extends ExcecaoParkControl {

    private static final long serialVersionUID = 1L;

    public ExcecaoDadosInvalidos(String mensagem) {
        super(mensagem);
    }
}
