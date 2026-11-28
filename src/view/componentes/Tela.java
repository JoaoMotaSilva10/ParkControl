package view.componentes;

/** Telas acessíveis pelo menu lateral. */
public enum Tela {
    DASHBOARD("Dashboard"),
    VAGAS("Vagas"),
    MOVIMENTACOES("Movimentações"),
    CLIENTES("Clientes"),
    COLABORADORES("Colaboradores"),
    RELATORIOS("Relatórios");

    private final String titulo;

    Tela(String titulo) {
        this.titulo = titulo;
    }

    public String getTitulo() {
        return titulo;
    }
}
