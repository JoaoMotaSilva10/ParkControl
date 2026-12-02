package util;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.util.Locale;

/** Conversões de valores para os textos mostrados na interface. */
public final class Formatador {

    private static final Locale BRASIL = Locale.forLanguageTag("pt-BR");
    private static final DateTimeFormatter DATA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/uuuu")
            .withResolverStyle(ResolverStyle.STRICT);

    private Formatador() {
    }

    public static String dataHora(LocalDateTime valor) {
        return valor == null ? "-" : valor.format(DATA_HORA);
    }

    public static String data(LocalDate valor) {
        return valor.format(DATA);
    }

    /** Converte dd/MM/aaaa; lança DateTimeParseException se a data não existir. */
    public static LocalDate lerData(String texto) {
        return LocalDate.parse(texto.trim(), DATA);
    }

    public static String moeda(BigDecimal valor) {
        if (valor == null) {
            return "-";
        }
        return NumberFormat.getCurrencyInstance(BRASIL).format(valor).replace(' ', ' ');
    }

    public static String duracao(long minutos) {
        long horas = minutos / 60;
        long resto = minutos % 60;
        return horas == 0 ? resto + " min" : horas + " h " + resto + " min";
    }

    public static String cpf(String cpf) {
        if (cpf == null || cpf.length() != 11 || !somenteDigitos(cpf)) {
            return cpf;
        }
        return cpf.substring(0, 3) + "." + cpf.substring(3, 6) + "." + cpf.substring(6, 9) + "-" + cpf.substring(9);
    }

    public static String telefone(String telefone) {
        if (telefone == null || (telefone.length() != 10 && telefone.length() != 11) || !somenteDigitos(telefone)) {
            return telefone;
        }
        int fim = telefone.length();
        return "(" + telefone.substring(0, 2) + ") " + telefone.substring(2, fim - 4) + "-"
                + telefone.substring(fim - 4);
    }

    private static boolean somenteDigitos(String texto) {
        for (int i = 0; i < texto.length(); i++) {
            if (texto.charAt(i) < '0' || texto.charAt(i) > '9') {
                return false;
            }
        }
        return true;
    }
}
