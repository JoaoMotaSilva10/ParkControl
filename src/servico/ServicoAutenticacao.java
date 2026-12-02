package servico;

import excecao.ExcecaoDadosInvalidos;

/** Login de demonstração (RF01). */
public class ServicoAutenticacao {

    private static final String USUARIO = "admin";
    private static final String SENHA = "admin";

    private boolean autenticado;

    public boolean autenticar(String usuario, String senha) throws ExcecaoDadosInvalidos {
        ServicoValidacao.exigirTexto(usuario, "Usuário");
        if (senha == null || senha.isEmpty()) {
            throw new ExcecaoDadosInvalidos("O campo Senha é obrigatório.");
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
