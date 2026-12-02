package servico;

import java.util.ArrayList;
import java.util.List;

import excecao.ExcecaoDadosInvalidos;
import excecao.ExcecaoParkControl;
import modelo.Cliente;
import modelo.Vaga;
import modelo.Veiculo;
import repositorio.BaseDados;

/** Ações de apoio para a apresentação do sistema. */
public class ServicoDemonstracao {

    private static final String[] MODELOS = { "Argo", "Polo", "Ka", "Fit", "Sandero" };

    private final BaseDados dados;
    private final ServicoEstacionamento estacionamento;

    public ServicoDemonstracao(BaseDados dados, ServicoEstacionamento estacionamento) {
        this.dados = dados;
        this.estacionamento = estacionamento;
    }

    /** Ocupa todas as vagas livres com veículos fictícios, para demonstrar a lotação (CT09). */
    public int lotarEstacionamento() throws ExcecaoParkControl {
        List<Cliente> clientes = new ArrayList<>(dados.getClientes().values());
        if (clientes.isEmpty()) {
            throw new ExcecaoDadosInvalidos("Cadastre um cliente antes de simular a lotação.");
        }
        int ocupadas = 0;
        int numero = 0;
        for (Vaga vaga : estacionamento.listarVagasLivres()) {
            String placa;
            do {
                placa = String.format("ZZZ%04d", numero++);
            } while (dados.getVeiculos().containsKey(placa)
                    || dados.buscarAtivaPorPlaca(placa) != null);
            Cliente dono = clientes.get(ocupadas % clientes.size());
            Veiculo veiculo = new Veiculo(placa, MODELOS[ocupadas % MODELOS.length], "Prata", dono.getCpf());
            estacionamento.registrarEntrada(veiculo, vaga.getCodigo());
            ocupadas++;
        }
        return ocupadas;
    }
}
