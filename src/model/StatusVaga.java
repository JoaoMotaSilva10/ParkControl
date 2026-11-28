package model;

public enum StatusVaga {
    LIVRE("Livre"), OCUPADA("Ocupada");

    private final String descricao;

    StatusVaga(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
