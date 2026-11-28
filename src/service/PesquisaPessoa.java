package service;

import java.text.Normalizer;
import java.util.Locale;

import model.Pessoa;

/** Comparação usada na pesquisa por nome (sem diferenciar acentos) ou CPF. */
final class PesquisaPessoa {

    private PesquisaPessoa() {
    }

    static boolean corresponde(Pessoa pessoa, String texto) {
        String procurado = simplificar(texto);
        if (procurado.isEmpty() || simplificar(pessoa.getNome()).contains(procurado)) {
            return true;
        }
        String numeros = ValidacaoService.somenteNumeros(texto);
        return !numeros.isEmpty() && pessoa.getCpf().contains(numeros);
    }

    private static String simplificar(String texto) {
        if (texto == null) {
            return "";
        }
        String semAcentos = Normalizer.normalize(texto, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return semAcentos.toLowerCase(Locale.ROOT).trim();
    }
}
