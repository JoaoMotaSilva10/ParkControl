package servico;

import java.util.Locale;

import modelo.Cliente;

/** Comparação usada na pesquisa por nome (sem diferenciar acentos) ou CPF. */
final class PesquisaCliente {

    private static final String COM_ACENTO = "áàâãäéèêëíìîïóòôõöúùûüç";
    private static final String SEM_ACENTO = "aaaaaeeeeiiiiooooouuuuc";

    private PesquisaCliente() {
    }

    static boolean corresponde(Cliente cliente, String texto) {
        String procurado = simplificar(texto);
        if (procurado.isEmpty() || simplificar(cliente.getNome()).contains(procurado)) {
            return true;
        }
        String numeros = ServicoValidacao.somenteNumeros(texto);
        return !numeros.isEmpty() && cliente.getCpf().contains(numeros);
    }

    private static String simplificar(String texto) {
        if (texto == null) {
            return "";
        }
        String minusculo = texto.toLowerCase(Locale.ROOT).trim();
        StringBuffer resultado = new StringBuffer();
        for (int i = 0; i < minusculo.length(); i++) {
            char c = minusculo.charAt(i);
            int posicao = COM_ACENTO.indexOf(c);
            if (posicao >= 0) {
                resultado.append(SEM_ACENTO.charAt(posicao));
            } else {
                resultado.append(c);
            }
        }
        return resultado.toString();
    }
}
