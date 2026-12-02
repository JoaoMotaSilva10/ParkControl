package modelo;

public enum SituacaoVaga {
    LIVRE("Livre"), OCUPADA("Ocupada");

    private final String descricao;

    SituacaoVaga(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
