package modelo;

public class Vaga {

    private final String codigo;
    private final String corredor;
    private final SituacaoVaga situacao;

    public Vaga(String codigo, String corredor, SituacaoVaga situacao) {
        this.codigo = codigo;
        this.corredor = corredor;
        this.situacao = situacao;
    }

    /** Cria uma cópia da vaga com outra situação. */
    public Vaga comSituacao(SituacaoVaga novaSituacao) {
        return new Vaga(codigo, corredor, novaSituacao);
    }

    public boolean estaLivre() {
        return situacao == SituacaoVaga.LIVRE;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getCorredor() {
        return corredor;
    }

    public SituacaoVaga getSituacao() {
        return situacao;
    }

    @Override
    public String toString() {
        return codigo;
    }
}
