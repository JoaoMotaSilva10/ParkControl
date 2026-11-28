package service;

import java.util.Locale;

import exception.DadosInvalidosException;

/** Normalização e validação dos dados digitados. */
public final class ValidacaoService {

    private ValidacaoService() {
    }

    // -------------------------------------------------------------------- CPF

    public static String somenteNumeros(String texto) {
        return texto == null ? "" : texto.replaceAll("\\D", "");
    }

    /** RN06: 11 dígitos, sem sequência repetida e com dígitos verificadores corretos. */
    public static boolean validarCpf(String cpf) {
        if (cpf == null || !cpf.trim().matches("[\\d.\\- ]+")) {
            return false;
        }
        String numeros = somenteNumeros(cpf);
        if (numeros.length() != 11 || numeros.matches("(\\d)\\1{10}")) {
            return false;
        }
        return numeros.equals(completarCpf(numeros.substring(0, 9)));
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

    public static String exigirCpf(String cpf) throws DadosInvalidosException {
        exigirTexto(cpf, "CPF");
        if (!validarCpf(cpf)) {
            throw new DadosInvalidosException("O CPF informado é inválido. Confira os 11 números.");
        }
        return somenteNumeros(cpf);
    }

    // ------------------------------------------------------------------ placa

    /** RN03: letras maiúsculas, sem espaços nem separadores. */
    public static String normalizarPlaca(String placa) {
        return placa == null ? "" : placa.toUpperCase(Locale.ROOT).replaceAll("[\\s.\\-]", "");
    }

    /** RN07: aceita o formato antigo (ABC1234) e o Mercosul (ABC1D23). */
    public static boolean validarPlaca(String placa) {
        return normalizarPlaca(placa).matches("[A-Z]{3}[0-9][A-Z0-9][0-9]{2}");
    }

    public static String exigirPlaca(String placa) throws DadosInvalidosException {
        exigirTexto(placa, "Placa");
        if (!validarPlaca(placa)) {
            throw new DadosInvalidosException("A placa deve seguir o formato ABC1234 ou ABC1D23.");
        }
        return normalizarPlaca(placa);
    }

    // ----------------------------------------------------------------- outros

    public static String exigirTexto(String texto, String nomeCampo) throws DadosInvalidosException {
        if (texto == null || texto.trim().isEmpty()) {
            throw new DadosInvalidosException("O campo " + nomeCampo + " é obrigatório.");
        }
        return texto.trim();
    }

    public static String exigirNome(String nome) throws DadosInvalidosException {
        String texto = exigirTexto(nome, "Nome");
        if (texto.length() < 3 || texto.matches(".*\\d.*")) {
            throw new DadosInvalidosException("O nome deve ter pelo menos 3 letras e não pode conter números.");
        }
        return texto;
    }

    public static String exigirTelefone(String telefone) throws DadosInvalidosException {
        exigirTexto(telefone, "Telefone");
        String numeros = somenteNumeros(telefone);
        if (!numeros.matches("\\d{10,11}")) {
            throw new DadosInvalidosException("O telefone deve ter DDD e número (10 ou 11 dígitos).");
        }
        return numeros;
    }

    /** O e-mail é opcional, mas precisa ser válido quando preenchido. */
    public static String validarEmail(String email) throws DadosInvalidosException {
        String texto = email == null ? "" : email.trim();
        if (!texto.isEmpty() && !texto.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
            throw new DadosInvalidosException("O e-mail informado é inválido.");
        }
        return texto;
    }
}
