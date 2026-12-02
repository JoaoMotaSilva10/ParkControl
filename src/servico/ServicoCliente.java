package servico;

import java.util.ArrayList;
import java.util.List;

import excecao.ExcecaoDadosInvalidos;
import excecao.ExcecaoRegistroEmUso;
import modelo.Cliente;
import modelo.Movimentacao;
import modelo.TipoOperacao;
import modelo.Veiculo;
import repositorio.BaseDados;

/** Cadastro de clientes e de seus veículos (RF02). */
public class ServicoCliente {

    private final BaseDados dados;

    public ServicoCliente(BaseDados dados) {
        this.dados = dados;
    }

    // --------------------------------------------------------------- clientes

    public Cliente cadastrarCliente(Cliente cliente) throws ExcecaoDadosInvalidos {
        Cliente valido = validar(cliente);
        if (buscarCliente(valido.getCpf()) != null) {
            throw new ExcecaoDadosInvalidos("Já existe um cliente cadastrado com este CPF.");
        }
        dados.getClientes().put(valido.getCpf(), valido);
        dados.registrarHistorico(TipoOperacao.CADASTRO, valido.getCpf(), "Cliente " + valido.getNome());
        return valido;
    }

    public Cliente atualizarCliente(Cliente cliente) throws ExcecaoDadosInvalidos {
        Cliente valido = validar(cliente);
        exigirCliente(dados, valido.getCpf());
        dados.getClientes().put(valido.getCpf(), valido);
        for (Movimentacao ativa : dados.listarAtivas()) {
            if (ativa.getCpfCliente().equals(valido.getCpf())) {
                dados.getMovimentacoes().put(ativa.getNumeroTicket(),
                        ativa.comCadastro(valido.getNome(), ativa.getModelo()));
            }
        }
        dados.registrarHistorico(TipoOperacao.EDICAO, valido.getCpf(), "Cliente " + valido.getNome());
        return valido;
    }

    /** RN09: não exclui cliente com veículo estacionado. Os veículos do cliente são excluídos junto. */
    public void excluirCliente(String cpf)
            throws ExcecaoDadosInvalidos, ExcecaoRegistroEmUso {
        Cliente cliente = exigirCliente(dados, cpf);
        for (Movimentacao ativa : dados.listarAtivas()) {
            if (ativa.getCpfCliente().equals(cpf)) {
                throw new ExcecaoRegistroEmUso("O cliente possui o veículo " + ativa.getPlaca()
                        + " estacionado na vaga " + ativa.getCodigoVaga()
                        + ". Registre a saída antes de excluir o cadastro.");
            }
        }
        for (Veiculo veiculo : listarVeiculos(cpf)) {
            dados.getVeiculos().remove(veiculo.getPlaca());
            dados.registrarHistorico(TipoOperacao.EXCLUSAO, veiculo.getPlaca(), "Veículo " + veiculo.getModelo());
        }
        dados.getClientes().remove(cpf);
        dados.registrarHistorico(TipoOperacao.EXCLUSAO, cpf, "Cliente " + cliente.getNome());
    }

    public Cliente buscarCliente(String cpf) {
        return dados.getClientes().get(cpf);
    }

    public List<Cliente> listarClientes() {
        return new ArrayList<>(dados.getClientes().values());
    }

    /** Pesquisa por parte do nome ou do CPF. Texto vazio retorna todos. */
    public List<Cliente> pesquisarClientes(String texto) {
        List<Cliente> encontrados = new ArrayList<>();
        for (Cliente cliente : listarClientes()) {
            if (PesquisaCliente.corresponde(cliente, texto)) {
                encontrados.add(cliente);
            }
        }
        return encontrados;
    }

    private Cliente validar(Cliente cliente) throws ExcecaoDadosInvalidos {
        return new Cliente(ServicoValidacao.exigirNome(cliente.getNome()),
                ServicoValidacao.exigirCpf(cliente.getCpf()), ServicoValidacao.exigirTelefone(cliente.getTelefone()),
                ServicoValidacao.validarEmail(cliente.getEmail()));
    }

    static Cliente exigirCliente(BaseDados base, String cpf) throws ExcecaoDadosInvalidos {
        Cliente cliente = base.getClientes().get(cpf);
        if (cliente == null) {
            throw new ExcecaoDadosInvalidos("Selecione um cliente cadastrado.");
        }
        return cliente;
    }

    // --------------------------------------------------------------- veículos

    /** RN03: se a placa já existir, atualiza o veículo em vez de criar outro. */
    public Veiculo salvarVeiculo(Veiculo veiculo)
            throws ExcecaoDadosInvalidos, ExcecaoRegistroEmUso {
        Veiculo salvo = gravarVeiculo(dados, veiculo);
        return salvo;
    }

    /** Valida o veículo e o cadastra (ou atualiza) na base informada. */
    static Veiculo gravarVeiculo(BaseDados base, Veiculo veiculo)
            throws ExcecaoDadosInvalidos, ExcecaoRegistroEmUso {
        Veiculo valido = new Veiculo(ServicoValidacao.exigirPlaca(veiculo.getPlaca()),
                ServicoValidacao.exigirTexto(veiculo.getModelo(), "Modelo"),
                ServicoValidacao.exigirTexto(veiculo.getCor(), "Cor"), veiculo.getCpfCliente());
        Cliente dono = exigirCliente(base, valido.getCpfCliente());
        Movimentacao ativa = base.buscarAtivaPorPlaca(valido.getPlaca());
        if (ativa != null && !ativa.getCpfCliente().equals(dono.getCpf())) {
            throw new ExcecaoRegistroEmUso("O veículo " + valido.getPlaca() + " está estacionado em nome de "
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
            throws ExcecaoDadosInvalidos, ExcecaoRegistroEmUso {
        Veiculo veiculo = buscarVeiculo(placa);
        if (veiculo == null) {
            throw new ExcecaoDadosInvalidos("Selecione um veículo cadastrado.");
        }
        Movimentacao ativa = dados.buscarAtivaPorPlaca(veiculo.getPlaca());
        if (ativa != null) {
            throw new ExcecaoRegistroEmUso("O veículo está estacionado na vaga " + ativa.getCodigoVaga()
                    + ". Registre a saída antes de excluí-lo.");
        }
        dados.getVeiculos().remove(veiculo.getPlaca());
        dados.registrarHistorico(TipoOperacao.EXCLUSAO, veiculo.getPlaca(), "Veículo " + veiculo.getModelo());
    }

    public Veiculo buscarVeiculo(String placa) {
        return dados.getVeiculos().get(ServicoValidacao.normalizarPlaca(placa));
    }

    public List<Veiculo> listarVeiculos(String cpfCliente) {
        List<Veiculo> encontrados = new ArrayList<>();
        for (Veiculo veiculo : dados.getVeiculos().values()) {
            if (veiculo.getCpfCliente().equals(cpfCliente)) {
                encontrados.add(veiculo);
            }
        }
        return encontrados;
    }
}
