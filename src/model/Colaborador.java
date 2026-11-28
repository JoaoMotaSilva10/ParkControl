package model;

public class Colaborador extends Pessoa {

    private final String funcao;

    public Colaborador(String nome, String cpf, String telefone, String funcao) {
        super(nome, cpf, telefone);
        this.funcao = funcao;
    }

    public String getFuncao() {
        return funcao;
    }
}
