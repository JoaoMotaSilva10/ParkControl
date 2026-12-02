package servico;

import java.util.Locale;

import excecao.ExcecaoDadosInvalidos;

/** Normalização e validação dos dados digitados. */
public final class ServicoValidacao {

    private ServicoValidacao() {
    }

    // -------------------------------------------------------------------- CPF

    public static String somenteNumeros(String texto) {
        if (texto == null) {
            return "";
        }
        StringBuffer numeros = new StringBuffer();
        for (int i = 0; i < texto.length(); i++) {
            if (ehDigito(texto.charAt(i))) {
                numeros.append(texto.charAt(i));
            }
        }
        return numeros.toString();
    }

    /** Verdadeiro para os caracteres de '0' a '9'. */
    public static boolean ehDigito(char c) {
        return c >= '0' && c <= '9';
    }

    private static boolean ehLetraMaiuscula(char c) {
        return c >= 'A' && c <= 'Z';
    }

    private static boolean contemDigito(String texto) {
        for (int i = 0; i < texto.length(); i++) {
            if (ehDigito(texto.charAt(i))) {
                return true;
            }
        }
        return false;
    }

    private static boolean contemEspaco(String texto) {
        for (int i = 0; i < texto.length(); i++) {
            if (Character.isWhitespace(texto.charAt(i))) {
                return true;
            }
        }
        return false;
    }

    /** RN06: 11 dígitos, sem sequência repetida e com dígitos verificadores corretos. */
    public static boolean validarCpf(String cpf) {
        if (cpf == null || cpf.trim().isEmpty()) {
            return false;
        }
        String texto = cpf.trim();
        for (int i = 0; i < texto.length(); i++) {
            char c = texto.charAt(i);
            if (!ehDigito(c) && c != '.' && c != '-' && c != ' ') {
                return false;
            }
        }
        String numeros = somenteNumeros(cpf);
        if (numeros.length() != 11 || todosIguais(numeros)) {
            return false;
        }
        return numeros.equals(completarCpf(numeros.substring(0, 9)));
    }

    /** CPFs como 111.111.111-11 passam no cálculo, mas não são válidos. */
    private static boolean todosIguais(String numeros) {
        for (int i = 1; i < numeros.length(); i++) {
            if (numeros.charAt(i) != numeros.charAt(0)) {
                return false;
            }
        }
        return true;
    }

    /** Acrescenta os dois dígitos verificadores aos nove primeiros números. */
    public static String completarCpf(String noveDigitos) {
        String comPrimeiro = noveDigitos + calcularDigito(noveDigitos);
        return comPrimeiro + calcularDigito(comPrimeiro);
    }

    private static int calcularDigito(String numeros) {
        int soma = 0;
        int peso = numeros.length() + 1;
        for (char c : numeros.toCharArray()) {
            soma += (c - '0') * peso;
            peso--;
        }
        int resto = soma % 11;
        return resto < 2 ? 0 : 11 - resto;
    }

    public static String exigirCpf(String cpf) throws ExcecaoDadosInvalidos {
        exigirTexto(cpf, "CPF");
        if (!validarCpf(cpf)) {
            throw new ExcecaoDadosInvalidos("O CPF informado é inválido. Confira os 11 números.");
        }
        return somenteNumeros(cpf);
    }

    // ------------------------------------------------------------------ placa

    /** RN03: letras maiúsculas, sem espaços nem separadores. */
    public static String normalizarPlaca(String placa) {
        if (placa == null) {
            return "";
        }
        String maiuscula = placa.toUpperCase(Locale.ROOT);
        StringBuffer resultado = new StringBuffer();
        for (int i = 0; i < maiuscula.length(); i++) {
            char c = maiuscula.charAt(i);
            if (!Character.isWhitespace(c) && c != '.' && c != '-') {
                resultado.append(c);
            }
        }
        return resultado.toString();
    }

    /** RN07: aceita o formato antigo (ABC1234) e o Mercosul (ABC1D23). */
    public static boolean validarPlaca(String placa) {
        String p = normalizarPlaca(placa);
        if (p.length() != 7) {
            return false;
        }
        for (int i = 0; i < 3; i++) {
            if (!ehLetraMaiuscula(p.charAt(i))) {
                return false;
            }
        }
        boolean quintoValido = ehLetraMaiuscula(p.charAt(4)) || ehDigito(p.charAt(4));
        return ehDigito(p.charAt(3)) && quintoValido && ehDigito(p.charAt(5)) && ehDigito(p.charAt(6));
    }

    public static String exigirPlaca(String placa) throws ExcecaoDadosInvalidos {
        exigirTexto(placa, "Placa");
        if (!validarPlaca(placa)) {
            throw new ExcecaoDadosInvalidos("A placa deve seguir o formato ABC1234 ou ABC1D23.");
        }
        return normalizarPlaca(placa);
    }

    // ----------------------------------------------------------------- outros

    public static String exigirTexto(String texto, String nomeCampo) throws ExcecaoDadosInvalidos {
        if (texto == null || texto.trim().isEmpty()) {
            throw new ExcecaoDadosInvalidos("O campo " + nomeCampo + " é obrigatório.");
        }
        return texto.trim();
    }

    public static String exigirNome(String nome) throws ExcecaoDadosInvalidos {
        String texto = exigirTexto(nome, "Nome");
        if (texto.length() < 3 || contemDigito(texto)) {
            throw new ExcecaoDadosInvalidos("O nome deve ter pelo menos 3 letras e não pode conter números.");
        }
        return texto;
    }

    public static String exigirTelefone(String telefone) throws ExcecaoDadosInvalidos {
        exigirTexto(telefone, "Telefone");
        String numeros = somenteNumeros(telefone);
        if (numeros.length() != 10 && numeros.length() != 11) {
            throw new ExcecaoDadosInvalidos("O telefone deve ter DDD e número (10 ou 11 dígitos).");
        }
        return numeros;
    }

    /** O e-mail é opcional, mas precisa ser válido quando preenchido. */
    public static String validarEmail(String email) throws ExcecaoDadosInvalidos {
        String texto = email == null ? "" : email.trim();
        if (!texto.isEmpty() && !emailValido(texto)) {
            throw new ExcecaoDadosInvalidos("O e-mail informado é inválido.");
        }
        return texto;
    }

    /** Um único @, algo antes dele, sem espaços e um ponto no meio do domínio (ex.: nome@site.com). */
    private static boolean emailValido(String texto) {
        int arroba = texto.indexOf('@');
        if (arroba <= 0 || arroba != texto.lastIndexOf('@') || contemEspaco(texto)) {
            return false;
        }
        String dominio = texto.substring(arroba + 1);
        for (int i = 1; i < dominio.length() - 1; i++) {
            if (dominio.charAt(i) == '.') {
                return true;
            }
        }
        return false;
    }
}
