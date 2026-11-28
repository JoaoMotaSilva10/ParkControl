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
        if (cpf == null || !cpf.matches("\\d{11}")) {
            return cpf;
        }
        return cpf.replaceAll("(\\d{3})(\\d{3})(\\d{3})(\\d{2})", "$1.$2.$3-$4");
    }

    public static String telefone(String telefone) {
        if (telefone == null || !telefone.matches("\\d{10,11}")) {
            return telefone;
        }
        return telefone.replaceAll("^(\\d{2})(\\d{4,5})(\\d{4})$", "($1) $2-$3");
    }
}
