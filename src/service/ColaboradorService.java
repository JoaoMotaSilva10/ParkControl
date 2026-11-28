package service;

import java.util.ArrayList;
import java.util.List;

import exception.ArquivoDadosException;
import exception.DadosInvalidosException;
import model.Colaborador;
import model.TipoOperacao;
import repository.ArquivoRepository;
import repository.BaseDados;

/** Cadastro de colaboradores (RF02). */
public class ColaboradorService {

    private final ArquivoRepository repositorio;

    public ColaboradorService(ArquivoRepository repositorio) {
        this.repositorio = repositorio;
    }

    public Colaborador cadastrarColaborador(Colaborador colaborador)
            throws DadosInvalidosException, ArquivoDadosException {
        Colaborador valido = validar(colaborador);
        if (buscarColaborador(valido.getCpf()) != null) {
            throw new DadosInvalidosException("Já existe um colaborador cadastrado com este CPF.");
        }
        gravar(valido, TipoOperacao.CADASTRO);
        return valido;
    }

    public Colaborador atualizarColaborador(Colaborador colaborador)
            throws DadosInvalidosException, ArquivoDadosException {
        Colaborador valido = validar(colaborador);
        exigirColaborador(valido.getCpf());
        gravar(valido, TipoOperacao.EDICAO);
        return valido;
    }

    public void excluirColaborador(String cpf) throws DadosInvalidosException, ArquivoDadosException {
        Colaborador colaborador = exigirColaborador(cpf);
        BaseDados nova = repositorio.iniciarAlteracao();
        nova.getColaboradores().remove(cpf);
        nova.registrarHistorico(TipoOperacao.EXCLUSAO, cpf, "Colaborador " + colaborador.getNome());
        repositorio.confirmar(nova);
    }

    public Colaborador buscarColaborador(String cpf) {
        return repositorio.getDados().getColaboradores().get(cpf);
    }

    public List<Colaborador> pesquisarColaboradores(String texto) {
        List<Colaborador> encontrados = new ArrayList<>();
        for (Colaborador colaborador : repositorio.getDados().getColaboradores().values()) {
            if (PesquisaPessoa.corresponde(colaborador, texto)) {
                encontrados.add(colaborador);
            }
        }
        return encontrados;
    }

    private void gravar(Colaborador colaborador, TipoOperacao tipo) throws ArquivoDadosException {
        BaseDados nova = repositorio.iniciarAlteracao();
        nova.getColaboradores().put(colaborador.getCpf(), colaborador);
        nova.registrarHistorico(tipo, colaborador.getCpf(), "Colaborador " + colaborador.getNome());
        repositorio.confirmar(nova);
    }

    private Colaborador exigirColaborador(String cpf) throws DadosInvalidosException {
        Colaborador colaborador = buscarColaborador(cpf);
        if (colaborador == null) {
            throw new DadosInvalidosException("Selecione um colaborador cadastrado.");
        }
        return colaborador;
    }

    private Colaborador validar(Colaborador colaborador) throws DadosInvalidosException {
        return new Colaborador(ValidacaoService.exigirNome(colaborador.getNome()),
                ValidacaoService.exigirCpf(colaborador.getCpf()),
                ValidacaoService.exigirTelefone(colaborador.getTelefone()),
                ValidacaoService.exigirTexto(colaborador.getFuncao(), "Função"));
    }
}
