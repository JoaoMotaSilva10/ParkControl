package service;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

import exception.ArquivoDadosException;
import repository.ArquivoRepository;

/** Ponto de acesso das telas aos serviços da aplicação. */
public final class Sistema {

    private static final AutenticacaoService AUTENTICACAO = new AutenticacaoService();
    private static ArquivoRepository repositorio;
    private static ClienteService clientes;
    private static ColaboradorService colaboradores;
    private static EstacionamentoService estacionamento;
    private static RelatorioService relatorios;
    private static DemonstracaoService demonstracao;

    private Sistema() {
    }

    /** Pasta "dados" do projeto; pode ser trocada com -Dparkcontrol.dados=caminho. */
    public static Path getPastaDados() {
        return Paths.get(System.getProperty("parkcontrol.dados", "dados"));
    }

    /** Cria os serviços e carrega os arquivos. */
    public static void iniciar() throws ArquivoDadosException {
        criarServicos(new ArquivoRepository(getPastaDados()));
        repositorio.carregarDados();
    }

    /** Alternativa quando os arquivos estão corrompidos: faz backup e recria os dados. */
    public static Path iniciarComDadosNovos() throws ArquivoDadosException {
        criarServicos(new ArquivoRepository(getPastaDados()));
        return repositorio.recriarDemonstracao();
    }

    private static void criarServicos(ArquivoRepository novoRepositorio) {
        repositorio = novoRepositorio;
        clientes = new ClienteService(repositorio);
        colaboradores = new ColaboradorService(repositorio);
        estacionamento = new EstacionamentoService(repositorio);
        relatorios = new RelatorioService(repositorio);
        demonstracao = new DemonstracaoService(repositorio, estacionamento);
    }

    public static List<String> getAvisos() {
        return repositorio.getAvisos();
    }

    public static AutenticacaoService autenticacao() {
        return AUTENTICACAO;
    }

    public static ClienteService clientes() {
        return clientes;
    }

    public static ColaboradorService colaboradores() {
        return colaboradores;
    }

    public static EstacionamentoService estacionamento() {
        return estacionamento;
    }

    public static RelatorioService relatorios() {
        return relatorios;
    }

    public static DemonstracaoService demonstracao() {
        return demonstracao;
    }
}
