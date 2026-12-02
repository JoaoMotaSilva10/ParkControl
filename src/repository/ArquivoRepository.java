package repository;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import exception.ArquivoDadosException;
import model.Cliente;
import model.Colaborador;
import model.Configuracao;
import model.Movimentacao;
import model.RegistroHistorico;
import model.StatusVaga;
import model.TipoOperacao;
import model.Vaga;
import model.Veiculo;

/**
 * Lê e grava os dados em arquivos CSV (UTF-8).
 * As alterações são feitas em uma cópia dos dados, que só substitui a atual
 * depois de gravada; assim, uma falha de gravação não deixa operação pela metade.
 */
public class ArquivoRepository {

    private static final String CLIENTES = "clientes.csv";
    private static final String VEICULOS = "veiculos.csv";
    private static final String COLABORADORES = "colaboradores.csv";
    private static final String VAGAS = "vagas.csv";
    private static final String MOVIMENTACOES = "movimentacoes.csv";
    private static final String HISTORICO = "historico.csv";
    private static final String CONFIGURACAO = "configuracao.csv";
    private static final String[] ARQUIVOS = { CLIENTES, VEICULOS, COLABORADORES, VAGAS, MOVIMENTACOES, HISTORICO,
            CONFIGURACAO };

    /** Indica que a própria leitura confere a quantidade de campos. */
    private static final int SEM_VERIFICAR = -1;

    private final Path pasta;
    private final List<String> avisos = new ArrayList<>();
    private BaseDados dados;

    public ArquivoRepository(Path pasta) {
        this.pasta = pasta;
    }

    public BaseDados getDados() {
        return dados;
    }

    /** Avisos da última carga (por exemplo, arquivos que não existiam). */
    public List<String> getAvisos() {
        return avisos;
    }

    /** Carrega os arquivos ou, na primeira execução, cria os dados de demonstração. */
    public void carregarDados() throws ArquivoDadosException {
        avisos.clear();
        if (primeiraExecucao()) {
            confirmar(DadosDemonstracao.criar());
            return;
        }
        BaseDados lida = new BaseDados();
        lerClientes(lida);
        lerVeiculos(lida);
        lerColaboradores(lida);
        lerMovimentacoes(lida);
        lerHistorico(lida);
        lerConfiguracao(lida);
        lerVagas(lida);
        ajustarSituacaoDasVagas(lida);
        dados = lida;
    }

    /** Cópia sobre a qual uma operação pode trabalhar antes de ser confirmada. */
    public BaseDados iniciarAlteracao() {
        return dados.copiar();
    }

    /** Grava a nova versão dos dados e só então passa a usá-la. */
    public void confirmar(BaseDados nova) throws ArquivoDadosException {
        try {
            salvarDados(nova);
        } catch (ArquivoDadosException e) {
            desfazerGravacaoParcial();
            throw e;
        }
        dados = nova;
    }

    /** Copia os arquivos atuais para uma subpasta e recria os dados de demonstração. */
    public Path recriarDemonstracao() throws ArquivoDadosException {
        String momento = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS"));
        Path backup = pasta.resolve("backup_" + momento);
        try {
            Files.createDirectories(backup);
            for (String nome : ARQUIVOS) {
                Path origem = pasta.resolve(nome);
                if (Files.exists(origem)) {
                    Files.copy(origem, backup.resolve(nome));
                }
            }
        } catch (IOException e) {
            throw new ArquivoDadosException("Não foi possível criar a cópia de segurança dos dados.", e);
        }
        avisos.clear();
        confirmar(DadosDemonstracao.criar());
        return backup;
    }

    private boolean primeiraExecucao() {
        for (String nome : ARQUIVOS) {
            if (Files.exists(pasta.resolve(nome))) {
                return false;
            }
        }
        return true;
    }

    private void desfazerGravacaoParcial() {
        if (dados == null) {
            return;
        }
        try {
            salvarDados(dados);
        } catch (ArquivoDadosException e) {
            // O erro original já será informado ao usuário.
        }
    }

    // ---------------------------------------------------------------- escrita

    private void salvarDados(BaseDados base) throws ArquivoDadosException {
        Map<String, List<String>> conteudo = new LinkedHashMap<>();
        conteudo.put(CLIENTES, linhasClientes(base));
        conteudo.put(VEICULOS, linhasVeiculos(base));
        conteudo.put(COLABORADORES, linhasColaboradores(base));
        conteudo.put(VAGAS, linhasVagas(base));
        conteudo.put(MOVIMENTACOES, linhasMovimentacoes(base));
        conteudo.put(HISTORICO, linhasHistorico(base));
        conteudo.put(CONFIGURACAO, linhasConfiguracao(base));
        String atual = "";
        try {
            Files.createDirectories(pasta);
            for (Map.Entry<String, List<String>> arquivo : conteudo.entrySet()) {
                atual = arquivo.getKey();
                Files.write(temporario(atual), arquivo.getValue(), StandardCharsets.UTF_8);
            }
            for (String nome : conteudo.keySet()) {
                atual = nome;
                Files.move(temporario(nome), pasta.resolve(nome), StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            throw new ArquivoDadosException("Não foi possível gravar o arquivo " + atual
                    + ". Verifique se ele está aberto em outro programa.", e);
        }
    }

    private Path temporario(String nome) {
        return pasta.resolve(nome + ".tmp");
    }

    private List<String> linhasClientes(BaseDados base) {
        List<String> linhas = iniciar("cpf;nome;telefone;email");
        for (Cliente c : base.getClientes().values()) {
            linhas.add(Csv.montarLinha(c.getCpf(), c.getNome(), c.getTelefone(), c.getEmail()));
        }
        return linhas;
    }

    private List<String> linhasVeiculos(BaseDados base) {
        List<String> linhas = iniciar("placa;modelo;cor;cpf_cliente");
        for (Veiculo v : base.getVeiculos().values()) {
            linhas.add(Csv.montarLinha(v.getPlaca(), v.getModelo(), v.getCor(), v.getCpfCliente()));
        }
        return linhas;
    }

    private List<String> linhasColaboradores(BaseDados base) {
        List<String> linhas = iniciar("cpf;nome;telefone;funcao");
        for (Colaborador c : base.getColaboradores().values()) {
            linhas.add(Csv.montarLinha(c.getCpf(), c.getNome(), c.getTelefone(), c.getFuncao()));
        }
        return linhas;
    }

    private List<String> linhasVagas(BaseDados base) {
        List<String> linhas = iniciar("codigo;corredor;status");
        for (Vaga v : base.getVagas().values()) {
            linhas.add(Csv.montarLinha(v.getCodigo(), v.getCorredor(), v.getStatus().name()));
        }
        return linhas;
    }

    private List<String> linhasMovimentacoes(BaseDados base) {
        List<String> linhas = iniciar(
                "ticket;placa;modelo;cpf_cliente;nome_cliente;vaga;entrada;saida;valor;ticket_perdido");
        for (Movimentacao m : base.getMovimentacoes().values()) {
            linhas.add(Csv.montarLinha(m.getNumeroTicket(), m.getPlaca(), m.getModelo(), m.getCpfCliente(),
                    m.getNomeCliente(), m.getCodigoVaga(), m.getEntrada(), m.getSaida(),
                    m.getValor(), m.isTicketPerdido()));
        }
        return linhas;
    }

    private List<String> linhasHistorico(BaseDados base) {
        List<String> linhas = iniciar("data_hora;tipo;identificacao;descricao");
        for (RegistroHistorico r : base.getHistorico()) {
            linhas.add(Csv.montarLinha(r.getDataHora(), r.getTipo().name(), r.getIdentificacao(), r.getDescricao()));
        }
        return linhas;
    }

    private List<String> linhasConfiguracao(BaseDados base) {
        Configuracao c = base.getConfiguracao();
        List<String> linhas = iniciar("nome;primeira_hora;hora_adicional;tolerancia_min;taxa_perda");
        linhas.add(Csv.montarLinha(c.getNomeEstacionamento(), c.getValorPrimeiraHora(), c.getValorHoraAdicional(),
                c.getToleranciaMinutos(), c.getTaxaTicketPerdido()));
        return linhas;
    }

    private List<String> iniciar(String cabecalho) {
        List<String> linhas = new ArrayList<>();
        linhas.add(cabecalho);
        return linhas;
    }

    // ---------------------------------------------------------------- leitura

    private void lerClientes(BaseDados base) throws ArquivoDadosException {
        lerArquivo(CLIENTES, 4,
                c -> base.getClientes().put(c.get(0), new Cliente(c.get(1), c.get(0), c.get(2), c.get(3))));
    }

    private void lerVeiculos(BaseDados base) throws ArquivoDadosException {
        lerArquivo(VEICULOS, 4,
                c -> base.getVeiculos().put(c.get(0), new Veiculo(c.get(0), c.get(1), c.get(2), c.get(3))));
    }

    private void lerColaboradores(BaseDados base) throws ArquivoDadosException {
        lerArquivo(COLABORADORES, 4, c -> base.getColaboradores().put(c.get(0),
                new Colaborador(c.get(1), c.get(0), c.get(2), c.get(3))));
    }

    private void lerVagas(BaseDados base) throws ArquivoDadosException {
        lerArquivo(VAGAS, 3, c -> base.getVagas().put(c.get(0),
                new Vaga(c.get(0), c.get(1), StatusVaga.valueOf(c.get(2)))));
        if (base.getVagas().isEmpty()) {
            base.criarVagasPadrao();
        }
    }

    private void lerMovimentacoes(BaseDados base) throws ArquivoDadosException {
        lerArquivo(MOVIMENTACOES, SEM_VERIFICAR, campos -> {
            List<String> c = removerPrevisaoAntiga(campos);
            base.getMovimentacoes().put(c.get(0), new Movimentacao(c.get(0), c.get(1), c.get(2), c.get(3), c.get(4),
                    c.get(5), LocalDateTime.parse(c.get(6)), lerDataOpcional(c.get(7)),
                    c.get(8).isEmpty() ? null : new BigDecimal(c.get(8)), Boolean.parseBoolean(c.get(9))));
        });
    }

    /** Arquivos de versões anteriores tinham a coluna "previsao" (posição 7), que deixou de existir. */
    private List<String> removerPrevisaoAntiga(List<String> campos) {
        List<String> c = new ArrayList<>(campos);
        if (c.size() == 11) {
            c.remove(7);
        }
        if (c.size() != 10) {
            throw new IllegalArgumentException("Quantidade de campos incorreta");
        }
        return c;
    }

    private void lerHistorico(BaseDados base) throws ArquivoDadosException {
        lerArquivo(HISTORICO, 4, c -> base.getHistorico().add(new RegistroHistorico(LocalDateTime.parse(c.get(0)),
                TipoOperacao.valueOf(c.get(1)), c.get(2), c.get(3))));
    }

    private void lerConfiguracao(BaseDados base) throws ArquivoDadosException {
        // Versões anteriores tinham uma sexta coluna (estacionamento alternativo), que é ignorada.
        lerArquivo(CONFIGURACAO, SEM_VERIFICAR, c -> {
            if (c.size() != 5 && c.size() != 6) {
                throw new IllegalArgumentException("Quantidade de campos incorreta");
            }
            base.setConfiguracao(new Configuracao(c.get(0), new BigDecimal(c.get(1)), new BigDecimal(c.get(2)),
                    Integer.parseInt(c.get(3)), new BigDecimal(c.get(4))));
        });
    }

    private LocalDateTime lerDataOpcional(String texto) {
        return texto.isEmpty() ? null : LocalDateTime.parse(texto);
    }

    /** As movimentações ativas definem quais vagas estão ocupadas. */
    private void ajustarSituacaoDasVagas(BaseDados base) throws ArquivoDadosException {
        for (Vaga vaga : new ArrayList<>(base.getVagas().values())) {
            base.getVagas().put(vaga.getCodigo(), vaga.comStatus(StatusVaga.LIVRE));
        }
        for (Movimentacao ativa : base.listarAtivas()) {
            Vaga vaga = base.getVagas().get(ativa.getCodigoVaga());
            if (vaga == null || !vaga.estaLivre()) {
                throw new ArquivoDadosException("A movimentação " + ativa.getNumeroTicket()
                        + " usa uma vaga inexistente ou repetida (" + ativa.getCodigoVaga() + ").");
            }
            base.getVagas().put(vaga.getCodigo(), vaga.comStatus(StatusVaga.OCUPADA));
        }
    }

    /** Ação aplicada a cada linha lida. */
    private interface LeitorLinha {
        void ler(List<String> campos);
    }

    private void lerArquivo(String nome, int quantidadeCampos, LeitorLinha leitor) throws ArquivoDadosException {
        Path arquivo = pasta.resolve(nome);
        if (!Files.exists(arquivo)) {
            avisos.add("O arquivo " + nome + " não foi encontrado e será recriado.");
            return;
        }
        List<String> linhas;
        try {
            linhas = Files.readAllLines(arquivo, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new ArquivoDadosException("Não foi possível ler o arquivo " + nome + ".", e);
        }
        for (int i = 1; i < linhas.size(); i++) {
            if (linhas.get(i).trim().isEmpty()) {
                continue;
            }
            List<String> campos = Csv.separarCampos(linhas.get(i));
            try {
                if (quantidadeCampos != SEM_VERIFICAR && campos.size() != quantidadeCampos) {
                    throw new IllegalArgumentException("Quantidade de campos incorreta");
                }
                leitor.ler(campos);
            } catch (RuntimeException e) {
                throw new ArquivoDadosException(
                        "O arquivo " + nome + " possui dados inválidos na linha " + (i + 1) + ".", e);
            }
        }
    }
}
