package modelo;

public enum TipoOperacao {
    CADASTRO("Cadastro"),
    EDICAO("Edição"),
    EXCLUSAO("Exclusão"),
    ENTRADA("Entrada"),
    SAIDA("Saída"),
    TICKET_PERDIDO("Ticket perdido");

    private final String descricao;

    TipoOperacao(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
