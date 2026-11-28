package service;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import exception.ArquivoDadosException;
import exception.DadosInvalidosException;
import exception.ParkControlException;
import model.Cliente;
import model.Vaga;
import model.Veiculo;
import repository.ArquivoRepository;

/** Ações de apoio para a apresentação do sistema. */
public class DemonstracaoService {

    private static final String[] MODELOS = { "Argo", "Polo", "Ka", "Fit", "Sandero" };
    private static final int[] PREVISOES = { 30, 45, 60, 90, 120 };

    private final ArquivoRepository repositorio;
    private final EstacionamentoService estacionamento;

    public DemonstracaoService(ArquivoRepository repositorio, EstacionamentoService estacionamento) {
        this.repositorio = repositorio;
        this.estacionamento = estacionamento;
    }

    public Path restaurarDados() throws ArquivoDadosException {
        return repositorio.recriarDemonstracao();
    }

    /** Ocupa todas as vagas livres com veículos fictícios, para demonstrar a lotação (CT09). */
    public int lotarEstacionamento() throws ParkControlException {
        List<Cliente> clientes = new ArrayList<>(repositorio.getDados().getClientes().values());
        if (clientes.isEmpty()) {
            throw new DadosInvalidosException("Cadastre um cliente antes de simular a lotação.");
        }
        int ocupadas = 0;
        int numero = 0;
        for (Vaga vaga : estacionamento.listarVagasLivres()) {
            String placa;
            do {
                placa = String.format("ZZZ%04d", numero++);
            } while (repositorio.getDados().getVeiculos().containsKey(placa)
                    || repositorio.getDados().buscarAtivaPorPlaca(placa) != null);
            Cliente dono = clientes.get(ocupadas % clientes.size());
            Veiculo veiculo = new Veiculo(placa, MODELOS[ocupadas % MODELOS.length], "Prata", dono.getCpf());
            estacionamento.registrarEntrada(veiculo, vaga.getCodigo(), PREVISOES[ocupadas % PREVISOES.length]);
            ocupadas++;
        }
        return ocupadas;
    }
}
