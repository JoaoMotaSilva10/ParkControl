package model;

public class Cliente extends Pessoa {

    private final String email;

    public Cliente(String nome, String cpf, String telefone, String email) {
        super(nome, cpf, telefone);
        this.email = email;
    }

    public String getEmail() {
        return email;
    }
}
