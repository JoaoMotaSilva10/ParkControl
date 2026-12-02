package view.componentes;

/** Telas acessíveis pelo menu lateral. */
public enum ItemTela {
    PAINEL("Painel"),
    VAGAS("Vagas"),
    MOVIMENTACOES("Movimentações"),
    CLIENTES("Clientes"),
    RELATORIOS("Relatórios");

    private final String titulo;

    ItemTela(String titulo) {
        this.titulo = titulo;
    }

    public String getTitulo() {
        return titulo;
    }
}
