package model;

public class Vaga {

    private final String codigo;
    private final String corredor;
    private final StatusVaga status;

    public Vaga(String codigo, String corredor, StatusVaga status) {
        this.codigo = codigo;
        this.corredor = corredor;
        this.status = status;
    }

    /** Cria uma cópia da vaga com outra situação. */
    public Vaga comStatus(StatusVaga novoStatus) {
        return new Vaga(codigo, corredor, novoStatus);
    }

    public boolean estaLivre() {
        return status == StatusVaga.LIVRE;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getCorredor() {
        return corredor;
    }

    public StatusVaga getStatus() {
        return status;
    }

    @Override
    public String toString() {
        return codigo;
    }
}
