package teste;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import exception.ArquivoDadosException;
import exception.DadosInvalidosException;
import exception.EstacionamentoLotadoException;
import exception.MovimentacaoNaoEncontradaException;
import exception.RegistroEmUsoException;
import exception.VagaIndisponivelException;
import exception.VeiculoJaEstacionadoException;
import model.Cliente;
import model.Colaborador;
import model.Configuracao;
import model.Movimentacao;
import model.Recibo;
import model.Ticket;
import model.Veiculo;
import repository.Csv;
import service.EstacionamentoService;
import service.Sistema;
import service.TarifaService;
import service.ValidacaoService;

/** Roteiro de testes CT01 a CT12 e regras de negócio. Executar como Java Application. */
public class RoteiroTestes {

    private static int aprovados;
    private static int reprovados;

    private interface Acao {
        void executar() throws Exception;
    }

    public static void main(String[] args) throws Exception {
        Path pasta = Files.createTempDirectory("parkcontrol-teste");
        System.setProperty("parkcontrol.dados", pasta.toString());
        Sistema.iniciar();

        testarLogin();
        testarValidacoes();
        testarCadastros();
        testarEntrada();
        testarSaidaETicketPerdido();
        testarTarifa();
        testarPersistencia();
        testarExportacao(pasta);
        testarLotacao();
        testarArquivos(pasta);

        System.out.println("\nAprovados: " + aprovados + " | Reprovados: " + reprovados);
        if (reprovados > 0) {
            System.exit(1);
        }
    }

    private static void testarLogin() throws Exception {
        conferir("CT01 login admin/admin", Sistema.autenticacao().autenticar("admin", "admin"));
        conferir("CT02 senha incorreta", !Sistema.autenticacao().autenticar("admin", "errada"));
        conferir("CT02 falha encerra sessão", !Sistema.autenticacao().estaAutenticado());
        esperar("CT02 usuário vazio", DadosInvalidosException.class, () -> Sistema.autenticacao().autenticar(" ", "x"));
        esperar("CT02 senha vazia", DadosInvalidosException.class,
                () -> Sistema.autenticacao().autenticar("admin", ""));
    }

    private static void testarValidacoes() {
        conferir("RN06 CPF válido com máscara", ValidacaoService.validarCpf("529.982.247-25"));
        conferir("RN06 dígito errado", !ValidacaoService.validarCpf("529.982.247-24"));
        conferir("RN06 sequência repetida", !ValidacaoService.validarCpf("111.111.111-11"));
        conferir("RN06 tamanho errado", !ValidacaoService.validarCpf("5299822472"));
        conferir("RN06 letras no meio", !ValidacaoService.validarCpf("529a98224725"));
        conferir("RN07 placa antiga", ValidacaoService.validarPlaca("abc-1234"));
        conferir("RN07 placa Mercosul", ValidacaoService.validarPlaca("abc 1d23"));
        conferir("RN07 placa inválida", !ValidacaoService.validarPlaca("AB12345"));
        conferir("RN07 placa vazia", !ValidacaoService.validarPlaca(""));
        conferir("CSV com ; e aspas",
                Csv.separarCampos(Csv.montarLinha("a;b", "c\"d", "")).equals(java.util.Arrays.asList("a;b", "c\"d", "")));
    }

    private static void testarCadastros() throws Exception {
        Sistema.clientes().cadastrarCliente(new Cliente("Maria Teste", "529.982.247-25", "(11) 98888-7777", ""));
        conferir("CT03 cliente salvo", Sistema.clientes().buscarCliente("52998224725") != null);
        esperar("CT04 CPF inválido", DadosInvalidosException.class, () -> Sistema.clientes()
                .cadastrarCliente(new Cliente("Outra Pessoa", "12345678900", "11988887777", "")));
        esperar("CT04 nome vazio", DadosInvalidosException.class,
                () -> Sistema.clientes().cadastrarCliente(new Cliente("", "11144477735", "11988887777", "")));
        esperar("CPF duplicado", DadosInvalidosException.class, () -> Sistema.clientes()
                .cadastrarCliente(new Cliente("Maria Teste", "52998224725", "11988887777", "")));
        Sistema.clientes().atualizarCliente(new Cliente("Maria Editada", "52998224725", "1133334444", "m@x.com"));
        conferir("Edição de cliente", Sistema.clientes().buscarCliente("52998224725").getNome().equals("Maria Editada"));
        conferir("Pesquisa sem acento", Sistema.clientes().pesquisarClientes("fabio").size() == 1);
        conferir("Pesquisa por CPF", Sistema.clientes().pesquisarClientes("529.982").size() == 1);

        int antes = totalVeiculos();
        Sistema.clientes().salvarVeiculo(new Veiculo("xyz-9a87", "Fusca", "Azul", "52998224725"));
        Sistema.clientes().salvarVeiculo(new Veiculo("XYZ9A87", "Fusca", "Verde", "52998224725"));
        conferir("RN03 placa repetida atualiza", totalVeiculos() == antes + 1
                && Sistema.clientes().buscarVeiculo("XYZ9A87").getCor().equals("Verde"));

        Sistema.colaboradores().cadastrarColaborador(new Colaborador("Paulo Teste", "11144477735", "1133334444", "Caixa"));
        Sistema.colaboradores().atualizarColaborador(new Colaborador("Paulo Teste", "11144477735", "1133334444", "Gerente"));
        conferir("Colaborador editado",
                Sistema.colaboradores().buscarColaborador("11144477735").getFuncao().equals("Gerente"));
        Sistema.colaboradores().excluirColaborador("11144477735");
        conferir("Colaborador excluído", Sistema.colaboradores().buscarColaborador("11144477735") == null);
    }

    private static void testarEntrada() throws Exception {
        EstacionamentoService servico = Sistema.estacionamento();
        Veiculo veiculo = new Veiculo("xyz 9a87", "Fusca", "Verde", "52998224725");
        Ticket ticket = servico.registrarEntrada(veiculo, "A01");
        conferir("CT05 vaga ocupada", !servico.consultarVaga("A01").estaLivre());
        conferir("CT05 ticket gerado", ticket.gerarTexto().contains("XYZ9A87") && ticket.getNumero().startsWith("T"));
        try {
            servico.registrarEntrada(veiculo, "A03");
            conferir("CT06 placa já estacionada", false);
        } catch (VeiculoJaEstacionadoException e) {
            conferir("CT06 placa já estacionada", e.getMovimentacao().getCodigoVaga().equals("A01"));
        }
        Movimentacao ocupacao = servico.buscarOcupacao("A01");
        conferir("CT07 dados da vaga ocupada",
                ocupacao.getNomeCliente().equals("Maria Editada") && ocupacao.getPlaca().equals("XYZ9A87"));
        Veiculo outro = new Veiculo("MNO5678", "Uno", "Vermelho", "52998224725");
        esperar("RN01 vaga ocupada", VagaIndisponivelException.class, () -> servico.registrarEntrada(outro, "A01"));
        conferir("RN01 falha não altera o veículo",
                !Sistema.clientes().buscarVeiculo("MNO5678").getCpfCliente().equals("52998224725"));
        esperar("RN01 vaga inexistente", VagaIndisponivelException.class, () -> servico.registrarEntrada(outro, "Z99"));
        esperar("RN02 placa inválida", DadosInvalidosException.class,
                () -> servico.registrarEntrada(new Veiculo("??", "X", "Y", "52998224725"), "A03"));
        esperar("RN02 sem cliente", DadosInvalidosException.class,
                () -> servico.registrarEntrada(new Veiculo("AAA1111", "X", "Y", null), "A03"));
        esperar("RN02 sem modelo", DadosInvalidosException.class,
                () -> servico.registrarEntrada(new Veiculo("AAA1111", "", "Y", "52998224725"), "A03"));
        esperar("RN09 cliente em uso", RegistroEmUsoException.class, () -> Sistema.clientes().excluirCliente("52998224725"));
        esperar("RN09 veículo em uso", RegistroEmUsoException.class, () -> Sistema.clientes().excluirVeiculo("XYZ9A87"));
    }

    private static void testarSaidaETicketPerdido() throws Exception {
        EstacionamentoService servico = Sistema.estacionamento();
        LocalDateTime saida = servico.buscarMovimentacaoAtiva("xyz-9a87").getEntrada().plusMinutes(130);
        Recibo recibo = servico.registrarSaida("xyz-9a87", saida);
        conferir("CT08 valor de 130 min", recibo.getTotal().toPlainString().equals("20.00"));
        conferir("CT08 vaga liberada", servico.consultarVaga("A01").estaLivre());
        java.util.List<Movimentacao> daVaga = servico.listarMovimentacoesDaVaga("A01");
        boolean emOrdem = true;
        for (int i = 1; i < daVaga.size(); i++) {
            emOrdem &= !daVaga.get(i).getEntrada().isBefore(daVaga.get(i - 1).getEntrada());
        }
        conferir("Movimentação da vaga em ordem de chegada", daVaga.size() >= 2 && emOrdem
                && daVaga.get(daVaga.size() - 1).getPlaca().equals("XYZ9A87")
                && EstacionamentoService.minutosDePermanencia(daVaga.get(daVaga.size() - 1)) == 130);
        esperar("CT08 saída repetida", MovimentacaoNaoEncontradaException.class,
                () -> servico.registrarSaida("XYZ9A87", saida));
        esperar("CT08 ticket encerrado", MovimentacaoNaoEncontradaException.class,
                () -> servico.registrarSaida(recibo.getMovimentacao().getNumeroTicket(), saida));
        Movimentacao ativa = servico.buscarMovimentacaoAtiva("ABC1D23");
        conferir("Busca por ticket",
                servico.buscarMovimentacaoAtiva(ativa.getNumeroTicket().toLowerCase()).getPlaca().equals("ABC1D23"));
        esperar("Saída antes da entrada", DadosInvalidosException.class,
                () -> servico.registrarSaida("ABC1D23", ativa.getEntrada().minusMinutes(1)));
        esperar("CT10 CPF não confere", DadosInvalidosException.class,
                () -> servico.registrarTicketPerdido("ABC1D23", "52998224725", EstacionamentoService.agora()));
        Recibo perdido = servico.registrarTicketPerdido("ABC1D23", ativa.getCpfCliente(),
                ativa.getEntrada().plusMinutes(61));
        conferir("CT10 taxa aplicada", perdido.getTotal().toPlainString().equals("45.00"));
        conferir("CT10 histórico", Sistema.relatorios().listarAtividadesRecentes(2).get(1).getTipo().name()
                .equals("TICKET_PERDIDO"));
    }

    private static void testarTarifa() {
        Configuracao c = Configuracao.padrao();
        String[] esperados = { "0.00", "0.00", "10.00", "10.00", "15.00", "15.00", "20.00" };
        int[] minutos = { 0, 10, 11, 60, 61, 120, 121 };
        for (int i = 0; i < minutos.length; i++) {
            conferir("Tarifa " + minutos[i] + " min",
                    TarifaService.calcularPermanencia(c, minutos[i]).toPlainString().equals(esperados[i]));
        }
    }

    private static void testarPersistencia() throws Exception {
        Sistema.clientes().salvarVeiculo(new Veiculo("QQQ1Q11", "Modelo; \"especial\"", "Azul", "52998224725"));
        int historico = Sistema.relatorios().listarAtividadesRecentes(9999).size();
        Sistema.iniciar();
        conferir("CT11 cliente recarregado", Sistema.clientes().buscarCliente("52998224725") != null);
        conferir("CT11 caracteres especiais",
                Sistema.clientes().buscarVeiculo("QQQ1Q11").getModelo().equals("Modelo; \"especial\""));
        conferir("CT11 histórico recarregado",
                Sistema.relatorios().listarAtividadesRecentes(9999).size() == historico);
        conferir("CT11 vagas recarregadas", Sistema.estacionamento().listarVagasLivres().size() == 17);
        conferir("CT11 sem avisos", Sistema.getAvisos().isEmpty());
    }

    private static void testarExportacao(Path pasta) throws Exception {
        LocalDate hoje = LocalDate.now();
        Path arquivo = pasta.resolve("exportacao.csv");
        List<Movimentacao> lista = Sistema.relatorios().listarMovimentacoes(hoje.minusDays(30), hoje.plusDays(1));
        Sistema.relatorios().exportarMovimentacoesCsv(arquivo, lista);
        List<String> linhas = Files.readAllLines(arquivo, StandardCharsets.UTF_8);
        conferir("CT12 linhas exportadas", linhas.size() == lista.size() + 1);
        conferir("CT12 colunas", Csv.separarCampos(linhas.get(1)).size() == 9);
        esperar("CT12 pasta inexistente", ArquivoDadosException.class, () -> Sistema.relatorios()
                .exportarMovimentacoesCsv(pasta.resolve("nao-existe").resolve("a.csv"), lista));
        esperar("Período invertido", DadosInvalidosException.class,
                () -> Sistema.relatorios().validarPeriodo(hoje, hoje.minusDays(1)));
    }

    private static void testarLotacao() throws Exception {
        Sistema.demonstracao().lotarEstacionamento();
        conferir("CT09 sem vagas", Sistema.estacionamento().listarVagasLivres().isEmpty());
        try {
            Sistema.estacionamento().registrarEntrada(new Veiculo("MNO5678", "Uno", "Vermelho", "52998224725"), null);
            conferir("CT09 lotação bloqueia", false);
        } catch (EstacionamentoLotadoException e) {
            conferir("CT09 lotação bloqueia", e.getMessage().startsWith("Estacionamento cheio"));
        }
    }

    private static void testarArquivos(Path pasta) throws Exception {
        Path movimentacoes = pasta.resolve("movimentacoes.csv");
        String linhaAntiga = "T20260101-9999;AAA1A11;Gol;52998224725;Maria;A01;2026-01-01T10:00;2026-01-01T11:00;"
                + "2026-01-01T10:30;10.00;false";
        Files.write(movimentacoes, (new String(Files.readAllBytes(movimentacoes), StandardCharsets.UTF_8) + linhaAntiga
                + "\n").getBytes(StandardCharsets.UTF_8));
        Sistema.iniciar();
        conferir("Arquivo da versão anterior", Sistema.relatorios()
                .listarMovimentacoes(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 1)).get(0).getSaida()
                .equals(LocalDateTime.of(2026, 1, 1, 10, 30)));
        Files.write(pasta.resolve("configuracao.csv"), ("nome;primeira_hora;hora_adicional;tolerancia_min;taxa_perda;"
                + "alternativa\nTeste;12.00;5.00;10;30.00;Outro\n").getBytes(StandardCharsets.UTF_8));
        Sistema.iniciar();
        conferir("Configuração da versão anterior", Sistema.getAvisos().isEmpty()
                && Sistema.estacionamento().getConfiguracao().getValorPrimeiraHora().toPlainString().equals("12.00"));
        Path clientes = pasta.resolve("clientes.csv");
        Files.delete(pasta.resolve("configuracao.csv"));
        Sistema.iniciar();
        conferir("Arquivo ausente gera aviso", Sistema.getAvisos().size() == 1);
        int antes = Sistema.clientes().listarClientes().size();
        Files.delete(clientes);
        Files.createDirectories(clientes.resolve("bloqueio"));
        esperar("Falha de gravação avisada", ArquivoDadosException.class, () -> Sistema.clientes()
                .cadastrarCliente(new Cliente("Nao Salva", "11144477735", "1133334444", "")));
        conferir("Falha não altera a memória", Sistema.clientes().listarClientes().size() == antes);
        Files.delete(clientes.resolve("bloqueio"));
        Files.delete(clientes);
        Files.write(clientes, "cpf;nome\nlinha quebrada".getBytes(StandardCharsets.UTF_8));
        esperar("Arquivo corrompido", ArquivoDadosException.class, Sistema::iniciar);
        Path backup = Sistema.iniciarComDadosNovos();
        conferir("Backup preservado", Files.exists(backup.resolve("clientes.csv")));
        conferir("Dados recriados", Sistema.clientes().listarClientes().size() == 8);
    }

    private static int totalVeiculos() {
        int total = 0;
        for (Cliente cliente : Sistema.clientes().listarClientes()) {
            total += Sistema.clientes().listarVeiculos(cliente.getCpf()).size();
        }
        return total;
    }

    private static void conferir(String nome, boolean condicao) {
        System.out.println((condicao ? "[OK]    " : "[FALHA] ") + nome);
        if (condicao) {
            aprovados++;
        } else {
            reprovados++;
        }
    }

    private static void esperar(String nome, Class<? extends Exception> tipo, Acao acao) {
        try {
            acao.executar();
            conferir(nome, false);
        } catch (Exception e) {
            conferir(nome, tipo.isInstance(e));
        }
    }
}
