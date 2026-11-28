package repository;

import java.util.ArrayList;
import java.util.List;

/** Montagem e leitura de linhas CSV separadas por ponto e vírgula. */
public final class Csv {

    private static final char SEPARADOR = ';';

    private Csv() {
    }

    public static String montarLinha(Object... campos) {
        StringBuilder linha = new StringBuilder();
        for (int i = 0; i < campos.length; i++) {
            if (i > 0) {
                linha.append(SEPARADOR);
            }
            linha.append(protegerCampo(campos[i]));
        }
        return linha.toString();
    }

    private static String protegerCampo(Object campo) {
        String texto = campo == null ? "" : campo.toString().replaceAll("[\\r\\n]+", " ");
        if (texto.indexOf(SEPARADOR) >= 0 || texto.indexOf('"') >= 0) {
            return '"' + texto.replace("\"", "\"\"") + '"';
        }
        return texto;
    }

    public static List<String> separarCampos(String linha) {
        List<String> campos = new ArrayList<>();
        StringBuilder atual = new StringBuilder();
        boolean entreAspas = false;
        for (int i = 0; i < linha.length(); i++) {
            char c = linha.charAt(i);
            if (entreAspas) {
                if (c != '"') {
                    atual.append(c);
                } else if (i + 1 < linha.length() && linha.charAt(i + 1) == '"') {
                    atual.append('"');
                    i++;
                } else {
                    entreAspas = false;
                }
            } else if (c == '"') {
                entreAspas = true;
            } else if (c == SEPARADOR) {
                campos.add(atual.toString());
                atual.setLength(0);
            } else {
                atual.append(c);
            }
        }
        campos.add(atual.toString());
        return campos;
    }
}
