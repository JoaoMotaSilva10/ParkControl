package servico;

import repositorio.BaseDados;
import repositorio.DadosDemonstracao;

/**
 * Ponto de acesso das telas aos serviços da aplicação. Os dados ficam somente em memória: a cada início o sistema
 * é preenchido com os dados de demonstração.
 */
public final class Sistema {

    private static final ServicoAutenticacao AUTENTICACAO = new ServicoAutenticacao();
    private static ServicoCliente clientes;
    private static ServicoEstacionamento estacionamento;
    private static ServicoRelatorio relatorios;
    private static ServicoDemonstracao demonstracao;

    private Sistema() {
    }

    /** Cria os dados de demonstração e os serviços que trabalham sobre eles. Também usado em "Restaurar dados". */
    public static void iniciar() {
        BaseDados dados = DadosDemonstracao.criar();
        clientes = new ServicoCliente(dados);
        estacionamento = new ServicoEstacionamento(dados);
        relatorios = new ServicoRelatorio(dados);
        demonstracao = new ServicoDemonstracao(dados, estacionamento);
    }

    public static ServicoAutenticacao autenticacao() {
        return AUTENTICACAO;
    }

    public static ServicoCliente clientes() {
        return clientes;
    }

    public static ServicoEstacionamento estacionamento() {
        return estacionamento;
    }

    public static ServicoRelatorio relatorios() {
        return relatorios;
    }

    public static ServicoDemonstracao demonstracao() {
        return demonstracao;
    }
}
