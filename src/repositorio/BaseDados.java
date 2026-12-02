package repositorio;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import modelo.Cliente;
import modelo.Configuracao;
import modelo.Movimentacao;
import modelo.RegistroHistorico;
import modelo.SituacaoVaga;
import modelo.TipoOperacao;
import modelo.Vaga;
import modelo.Veiculo;

/** Conjunto de todos os dados do sistema em memória. */
public class BaseDados {

    private final Map<String, Cliente> clientes = new LinkedHashMap<>();
    private final Map<String, Veiculo> veiculos = new LinkedHashMap<>();
    private final Map<String, Vaga> vagas = new LinkedHashMap<>();
    private final Map<String, Movimentacao> movimentacoes = new LinkedHashMap<>();
    private final List<RegistroHistorico> historico = new ArrayList<>();
    private Configuracao configuracao = Configuracao.padrao();

    /** RN10: acrescenta uma operação ao histórico. */
    public void registrarHistorico(TipoOperacao tipo, String identificacao, String descricao) {
        LocalDateTime agora = LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);
        historico.add(new RegistroHistorico(agora, tipo, identificacao, descricao));
    }

    /** Cria as 20 vagas padrão, divididas em dois corredores. */
    public void criarVagasPadrao() {
        for (String corredor : new String[] { "A", "B" }) {
            for (int numero = 1; numero <= 10; numero++) {
                String codigo = String.format("%s%02d", corredor, numero);
                vagas.put(codigo, new Vaga(codigo, corredor, SituacaoVaga.LIVRE));
            }
        }
    }

    /** Movimentação ativa da placa, ou null. */
    public Movimentacao buscarAtivaPorPlaca(String placa) {
        for (Movimentacao movimentacao : movimentacoes.values()) {
            if (movimentacao.estaAtiva() && movimentacao.getPlaca().equals(placa)) {
                return movimentacao;
            }
        }
        return null;
    }

    public List<Movimentacao> listarAtivas() {
        List<Movimentacao> ativas = new ArrayList<>();
        for (Movimentacao movimentacao : movimentacoes.values()) {
            if (movimentacao.estaAtiva()) {
                ativas.add(movimentacao);
            }
        }
        return ativas;
    }

    public Map<String, Cliente> getClientes() {
        return clientes;
    }

    public Map<String, Veiculo> getVeiculos() {
        return veiculos;
    }

    public Map<String, Vaga> getVagas() {
        return vagas;
    }

    public Map<String, Movimentacao> getMovimentacoes() {
        return movimentacoes;
    }

    public List<RegistroHistorico> getHistorico() {
        return historico;
    }

    public Configuracao getConfiguracao() {
        return configuracao;
    }

    public void setConfiguracao(Configuracao configuracao) {
        this.configuracao = configuracao;
    }
}
