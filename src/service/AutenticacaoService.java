package service;

import exception.DadosInvalidosException;

/** Login de demonstração (RF01). */
public class AutenticacaoService {

    private static final String USUARIO = "admin";
    private static final String SENHA = "admin";

    private boolean autenticado;

    public boolean autenticar(String usuario, String senha) throws DadosInvalidosException {
        ValidacaoService.exigirTexto(usuario, "Usuário");
        if (senha == null || senha.isEmpty()) {
            throw new DadosInvalidosException("O campo Senha é obrigatório.");
        }
        autenticado = USUARIO.equals(usuario.trim()) && SENHA.equals(senha);
        return autenticado;
    }

    public boolean estaAutenticado() {
        return autenticado;
    }

    public void sair() {
        autenticado = false;
    }
}
