package model;

/** Dados comuns a clientes e colaboradores. O CPF é guardado somente com números. */
public abstract class Pessoa {

    private final String nome;
    private final String cpf;
    private final String telefone;

    protected Pessoa(String nome, String cpf, String telefone) {
        this.nome = nome;
        this.cpf = cpf;
        this.telefone = telefone;
    }

    public String getNome() {
        return nome;
    }

    public String getCpf() {
        return cpf;
    }

    public String getTelefone() {
        return telefone;
    }
}
