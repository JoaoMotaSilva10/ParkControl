package service;

import java.util.ArrayList;
import java.util.List;

import exception.ArquivoDadosException;
import exception.DadosInvalidosException;
import exception.RegistroEmUsoException;
import model.Cliente;
import model.Movimentacao;
import model.TipoOperacao;
import model.Veiculo;
import repository.ArquivoRepository;
import repository.BaseDados;

/** Cadastro de clientes e de seus veículos (RF02). */
public class ClienteService {

    private final ArquivoRepository repositorio;

    public ClienteService(ArquivoRepository repositorio) {
        this.repositorio = repositorio;
    }

    // --------------------------------------------------------------- clientes

    public Cliente cadastrarCliente(Cliente cliente) throws DadosInvalidosException, ArquivoDadosException {
        Cliente valido = validar(cliente);
        if (buscarCliente(valido.getCpf()) != null) {
            throw new DadosInvalidosException("Já existe um cliente cadastrado com este CPF.");
        }
        BaseDados nova = repositorio.iniciarAlteracao();
        nova.getClientes().put(valido.getCpf(), valido);
        nova.registrarHistorico(TipoOperacao.CADASTRO, valido.getCpf(), "Cliente " + valido.getNome());
        repositorio.confirmar(nova);
        return valido;
    }

    public Cliente atualizarCliente(Cliente cliente) throws DadosInvalidosException, ArquivoDadosException {
        Cliente valido = validar(cliente);
        exigirCliente(repositorio.getDados(), valido.getCpf());
        BaseDados nova = repositorio.iniciarAlteracao();
        nova.getClientes().put(valido.getCpf(), valido);
        for (Movimentacao ativa : nova.listarAtivas()) {
            if (ativa.getCpfCliente().equals(valido.getCpf())) {
                nova.getMovimentacoes().put(ativa.getNumeroTicket(),
                        ativa.comCadastro(valido.getNome(), ativa.getModelo()));
            }
        }
        nova.registrarHistorico(TipoOperacao.EDICAO, valido.getCpf(), "Cliente " + valido.getNome());
        repositorio.confirmar(nova);
        return valido;
    }

    /** RN09: não exclui cliente com veículo estacionado. Os veículos do cliente são excluídos junto. */
    public void excluirCliente(String cpf)
            throws DadosInvalidosException, RegistroEmUsoException, ArquivoDadosException {
        Cliente cliente = exigirCliente(repositorio.getDados(), cpf);
        for (Movimentacao ativa : repositorio.getDados().listarAtivas()) {
            if (ativa.getCpfCliente().equals(cpf)) {
                throw new RegistroEmUsoException("O cliente possui o veículo " + ativa.getPlaca()
                        + " estacionado na vaga " + ativa.getCodigoVaga()
                        + ". Registre a saída antes de excluir o cadastro.");
            }
        }
        BaseDados nova = repositorio.iniciarAlteracao();
        for (Veiculo veiculo : listarVeiculos(cpf)) {
            nova.getVeiculos().remove(veiculo.getPlaca());
            nova.registrarHistorico(TipoOperacao.EXCLUSAO, veiculo.getPlaca(), "Veículo " + veiculo.getModelo());
        }
        nova.getClientes().remove(cpf);
        nova.registrarHistorico(TipoOperacao.EXCLUSAO, cpf, "Cliente " + cliente.getNome());
        repositorio.confirmar(nova);
    }

    public Cliente buscarCliente(String cpf) {
        return repositorio.getDados().getClientes().get(cpf);
    }

    public List<Cliente> listarClientes() {
        return new ArrayList<>(repositorio.getDados().getClientes().values());
    }

    /** Pesquisa por parte do nome ou do CPF. Texto vazio retorna todos. */
    public List<Cliente> pesquisarClientes(String texto) {
        List<Cliente> encontrados = new ArrayList<>();
        for (Cliente cliente : listarClientes()) {
            if (PesquisaPessoa.corresponde(cliente, texto)) {
                encontrados.add(cliente);
            }
        }
        return encontrados;
    }

    private Cliente validar(Cliente cliente) throws DadosInvalidosException {
        return new Cliente(ValidacaoService.exigirNome(cliente.getNome()),
                ValidacaoService.exigirCpf(cliente.getCpf()), ValidacaoService.exigirTelefone(cliente.getTelefone()),
                ValidacaoService.validarEmail(cliente.getEmail()));
    }

    static Cliente exigirCliente(BaseDados base, String cpf) throws DadosInvalidosException {
        Cliente cliente = base.getClientes().get(cpf);
        if (cliente == null) {
            throw new DadosInvalidosException("Selecione um cliente cadastrado.");
        }
        return cliente;
    }

    // --------------------------------------------------------------- veículos

    /** RN03: se a placa já existir, atualiza o veículo em vez de criar outro. */
    public Veiculo salvarVeiculo(Veiculo veiculo)
            throws DadosInvalidosException, RegistroEmUsoException, ArquivoDadosException {
        BaseDados nova = repositorio.iniciarAlteracao();
        Veiculo salvo = gravarVeiculo(nova, veiculo);
        repositorio.confirmar(nova);
        return salvo;
    }

    /** Valida e grava o veículo na base informada, sem confirmar a alteração. */
    static Veiculo gravarVeiculo(BaseDados base, Veiculo veiculo)
            throws DadosInvalidosException, RegistroEmUsoException {
        Veiculo valido = new Veiculo(ValidacaoService.exigirPlaca(veiculo.getPlaca()),
                ValidacaoService.exigirTexto(veiculo.getModelo(), "Modelo"),
                ValidacaoService.exigirTexto(veiculo.getCor(), "Cor"), veiculo.getCpfCliente());
        Cliente dono = exigirCliente(base, valido.getCpfCliente());
        Movimentacao ativa = base.buscarAtivaPorPlaca(valido.getPlaca());
        if (ativa != null && !ativa.getCpfCliente().equals(dono.getCpf())) {
            throw new RegistroEmUsoException("O veículo " + valido.getPlaca() + " está estacionado em nome de "
                    + ativa.getNomeCliente() + ". Registre a saída antes de trocar o cliente.");
        }
        if (ativa != null) {
            base.getMovimentacoes().put(ativa.getNumeroTicket(),
                    ativa.comCadastro(dono.getNome(), valido.getModelo()));
        }
        Veiculo anterior = base.getVeiculos().put(valido.getPlaca(), valido);
        if (anterior == null) {
            base.registrarHistorico(TipoOperacao.CADASTRO, valido.getPlaca(), "Veículo " + valido.getModelo());
        } else if (mudou(anterior, valido)) {
            base.registrarHistorico(TipoOperacao.EDICAO, valido.getPlaca(), "Veículo " + valido.getModelo());
        }
        return valido;
    }

    private static boolean mudou(Veiculo anterior, Veiculo atual) {
        return !anterior.getModelo().equals(atual.getModelo()) || !anterior.getCor().equals(atual.getCor())
                || !anterior.getCpfCliente().equals(atual.getCpfCliente());
    }

    /** RN09: não exclui veículo estacionado. */
    public void excluirVeiculo(String placa)
            throws DadosInvalidosException, RegistroEmUsoException, ArquivoDadosException {
        Veiculo veiculo = buscarVeiculo(placa);
        if (veiculo == null) {
            throw new DadosInvalidosException("Selecione um veículo cadastrado.");
        }
        Movimentacao ativa = repositorio.getDados().buscarAtivaPorPlaca(veiculo.getPlaca());
        if (ativa != null) {
            throw new RegistroEmUsoException("O veículo está estacionado na vaga " + ativa.getCodigoVaga()
                    + ". Registre a saída antes de excluí-lo.");
        }
        BaseDados nova = repositorio.iniciarAlteracao();
        nova.getVeiculos().remove(veiculo.getPlaca());
        nova.registrarHistorico(TipoOperacao.EXCLUSAO, veiculo.getPlaca(), "Veículo " + veiculo.getModelo());
        repositorio.confirmar(nova);
    }

    public Veiculo buscarVeiculo(String placa) {
        return repositorio.getDados().getVeiculos().get(ValidacaoService.normalizarPlaca(placa));
    }

    public List<Veiculo> listarVeiculos(String cpfCliente) {
        List<Veiculo> encontrados = new ArrayList<>();
        for (Veiculo veiculo : repositorio.getDados().getVeiculos().values()) {
            if (veiculo.getCpfCliente().equals(cpfCliente)) {
                encontrados.add(veiculo);
            }
        }
        return encontrados;
    }
}
