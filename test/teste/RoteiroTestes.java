package teste;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import excecao.ExcecaoDadosInvalidos;
import excecao.ExcecaoEstacionamentoLotado;
import excecao.ExcecaoMovimentacaoNaoEncontrada;
import excecao.ExcecaoRegistroEmUso;
import excecao.ExcecaoVagaIndisponivel;
import excecao.ExcecaoVeiculoJaEstacionado;
import modelo.Cliente;
import modelo.Configuracao;
import modelo.Movimentacao;
import modelo.Recibo;
import modelo.Ticket;
import modelo.Veiculo;
import servico.ServicoEstacionamento;
import servico.Sistema;
import servico.ServicoTarifa;
import servico.ServicoValidacao;

/** Roteiro de testes CT01 a CT12 e regras de negócio. Executar como Java Application. */
public class RoteiroTestes {

    private static int aprovados;
    private static int reprovados;

    public static void main(String[] args) throws Exception {
        Sistema.iniciar();

        testarLogin();
        testarValidacoes();
        testarCadastros();
        testarEntrada();
        testarSaidaETicketPerdido();
        testarTarifa();
        testarRelatorios();
        testarLotacao();
        testarRestauracao();

        System.out.println("\nAprovados: " + aprovados + " | Reprovados: " + reprovados);
        if (reprovados > 0) {
            System.exit(1);
        }
    }

    private static void testarLogin() throws Exception {
        conferir("CT01 login admin/admin", Sistema.autenticacao().autenticar("admin", "admin"));
        conferir("CT02 senha incorreta", !Sistema.autenticacao().autenticar("admin", "errada"));
        conferir("CT02 falha encerra sessão", !Sistema.autenticacao().estaAutenticado());
        try {
            Sistema.autenticacao().autenticar(" ", "x");
            conferir("CT02 usuário vazio", false);
        } catch (ExcecaoDadosInvalidos ex) {
            conferir("CT02 usuário vazio", true);
        } catch (Exception ex) {
            conferir("CT02 usuário vazio", false);
        }
        try {
            Sistema.autenticacao().autenticar("admin", "");
            conferir("CT02 senha vazia", false);
        } catch (ExcecaoDadosInvalidos ex) {
            conferir("CT02 senha vazia", true);
        } catch (Exception ex) {
            conferir("CT02 senha vazia", false);
        }
    }

    private static void testarValidacoes() {
        conferir("RN06 CPF válido com máscara", ServicoValidacao.validarCpf("529.982.247-25"));
        conferir("RN06 dígito errado", !ServicoValidacao.validarCpf("529.982.247-24"));
        conferir("RN06 sequência repetida", !ServicoValidacao.validarCpf("111.111.111-11"));
        conferir("RN06 tamanho errado", !ServicoValidacao.validarCpf("5299822472"));
        conferir("RN06 letras no meio", !ServicoValidacao.validarCpf("529a98224725"));
        conferir("RN07 placa antiga", ServicoValidacao.validarPlaca("abc-1234"));
        conferir("RN07 placa Mercosul", ServicoValidacao.validarPlaca("abc 1d23"));
        conferir("RN07 placa inválida", !ServicoValidacao.validarPlaca("AB12345"));
        conferir("RN07 placa vazia", !ServicoValidacao.validarPlaca(""));
    }

    private static void testarCadastros() throws Exception {
        Sistema.clientes().cadastrarCliente(new Cliente("Maria Teste", "529.982.247-25", "(11) 98888-7777", ""));
        conferir("CT03 cliente salvo", Sistema.clientes().buscarCliente("52998224725") != null);
        try {
            Sistema.clientes().cadastrarCliente(new Cliente("Outra Pessoa", "12345678900", "11988887777", ""));
            conferir("CT04 CPF inválido", false);
        } catch (ExcecaoDadosInvalidos ex) {
            conferir("CT04 CPF inválido", true);
        } catch (Exception ex) {
            conferir("CT04 CPF inválido", false);
        }
        try {
            Sistema.clientes().cadastrarCliente(new Cliente("", "11144477735", "11988887777", ""));
            conferir("CT04 nome vazio", false);
        } catch (ExcecaoDadosInvalidos ex) {
            conferir("CT04 nome vazio", true);
        } catch (Exception ex) {
            conferir("CT04 nome vazio", false);
        }
        try {
            Sistema.clientes().cadastrarCliente(new Cliente("Maria Teste", "52998224725", "11988887777", ""));
            conferir("CPF duplicado", false);
        } catch (ExcecaoDadosInvalidos ex) {
            conferir("CPF duplicado", true);
        } catch (Exception ex) {
            conferir("CPF duplicado", false);
        }
        Sistema.clientes().atualizarCliente(new Cliente("Maria Editada", "52998224725", "1133334444", "m@x.com"));
        conferir("Edição de cliente", Sistema.clientes().buscarCliente("52998224725").getNome().equals("Maria Editada"));
        conferir("Pesquisa sem acento", Sistema.clientes().pesquisarClientes("fabio").size() == 1);
        conferir("Pesquisa por CPF", Sistema.clientes().pesquisarClientes("529.982").size() == 1);

        int antes = totalVeiculos();
        Sistema.clientes().salvarVeiculo(new Veiculo("xyz-9a87", "Fusca", "Azul", "52998224725"));
        Sistema.clientes().salvarVeiculo(new Veiculo("XYZ9A87", "Fusca", "Verde", "52998224725"));
        conferir("RN03 placa repetida atualiza", totalVeiculos() == antes + 1
                && Sistema.clientes().buscarVeiculo("XYZ9A87").getCor().equals("Verde"));

    }

    private static void testarEntrada() throws Exception {
        ServicoEstacionamento servico = Sistema.estacionamento();
        Veiculo veiculo = new Veiculo("xyz 9a87", "Fusca", "Verde", "52998224725");
        Ticket ticket = servico.registrarEntrada(veiculo, "A01");
        conferir("CT05 vaga ocupada", !servico.consultarVaga("A01").estaLivre());
        conferir("CT05 ticket gerado", ticket.gerarTexto().contains("XYZ9A87") && ticket.getNumero().startsWith("T"));
        try {
            servico.registrarEntrada(veiculo, "A03");
            conferir("CT06 placa já estacionada", false);
        } catch (ExcecaoVeiculoJaEstacionado e) {
            conferir("CT06 placa já estacionada", e.getMovimentacao().getCodigoVaga().equals("A01"));
        }
        Movimentacao ocupacao = servico.buscarOcupacao("A01");
        conferir("CT07 dados da vaga ocupada",
                ocupacao.getNomeCliente().equals("Maria Editada") && ocupacao.getPlaca().equals("XYZ9A87"));
        Veiculo outro = new Veiculo("MNO5678", "Uno", "Vermelho", "52998224725");
        try {
            servico.registrarEntrada(outro, "A01");
            conferir("RN01 vaga ocupada", false);
        } catch (ExcecaoVagaIndisponivel ex) {
            conferir("RN01 vaga ocupada", true);
        } catch (Exception ex) {
            conferir("RN01 vaga ocupada", false);
        }
        conferir("RN01 falha não altera o veículo",
                !Sistema.clientes().buscarVeiculo("MNO5678").getCpfCliente().equals("52998224725"));
        try {
            servico.registrarEntrada(outro, "Z99");
            conferir("RN01 vaga inexistente", false);
        } catch (ExcecaoVagaIndisponivel ex) {
            conferir("RN01 vaga inexistente", true);
        } catch (Exception ex) {
            conferir("RN01 vaga inexistente", false);
        }
        try {
            servico.registrarEntrada(new Veiculo("??", "X", "Y", "52998224725"), "A03");
            conferir("RN02 placa inválida", false);
        } catch (ExcecaoDadosInvalidos ex) {
            conferir("RN02 placa inválida", true);
        } catch (Exception ex) {
            conferir("RN02 placa inválida", false);
        }
        try {
            servico.registrarEntrada(new Veiculo("AAA1111", "X", "Y", null), "A03");
            conferir("RN02 sem cliente", false);
        } catch (ExcecaoDadosInvalidos ex) {
            conferir("RN02 sem cliente", true);
        } catch (Exception ex) {
            conferir("RN02 sem cliente", false);
        }
        try {
            servico.registrarEntrada(new Veiculo("AAA1111", "", "Y", "52998224725"), "A03");
            conferir("RN02 sem modelo", false);
        } catch (ExcecaoDadosInvalidos ex) {
            conferir("RN02 sem modelo", true);
        } catch (Exception ex) {
            conferir("RN02 sem modelo", false);
        }
        try {
            Sistema.clientes().excluirCliente("52998224725");
            conferir("RN09 cliente em uso", false);
        } catch (ExcecaoRegistroEmUso ex) {
            conferir("RN09 cliente em uso", true);
        } catch (Exception ex) {
            conferir("RN09 cliente em uso", false);
        }
        try {
            Sistema.clientes().excluirVeiculo("XYZ9A87");
            conferir("RN09 veículo em uso", false);
        } catch (ExcecaoRegistroEmUso ex) {
            conferir("RN09 veículo em uso", true);
        } catch (Exception ex) {
            conferir("RN09 veículo em uso", false);
        }
    }

    private static void testarSaidaETicketPerdido() throws Exception {
        ServicoEstacionamento servico = Sistema.estacionamento();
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
                && ServicoEstacionamento.minutosDePermanencia(daVaga.get(daVaga.size() - 1)) == 130);
        try {
            servico.registrarSaida("XYZ9A87", saida);
            conferir("CT08 saída repetida", false);
        } catch (ExcecaoMovimentacaoNaoEncontrada ex) {
            conferir("CT08 saída repetida", true);
        } catch (Exception ex) {
            conferir("CT08 saída repetida", false);
        }
        try {
            servico.registrarSaida(recibo.getMovimentacao().getNumeroTicket(), saida);
            conferir("CT08 ticket encerrado", false);
        } catch (ExcecaoMovimentacaoNaoEncontrada ex) {
            conferir("CT08 ticket encerrado", true);
        } catch (Exception ex) {
            conferir("CT08 ticket encerrado", false);
        }
        Movimentacao ativa = servico.buscarMovimentacaoAtiva("ABC1D23");
        conferir("Busca por ticket",
                servico.buscarMovimentacaoAtiva(ativa.getNumeroTicket().toLowerCase()).getPlaca().equals("ABC1D23"));
        try {
            servico.registrarSaida("ABC1D23", ativa.getEntrada().minusMinutes(1));
            conferir("Saída antes da entrada", false);
        } catch (ExcecaoDadosInvalidos ex) {
            conferir("Saída antes da entrada", true);
        } catch (Exception ex) {
            conferir("Saída antes da entrada", false);
        }
        try {
            servico.registrarTicketPerdido("ABC1D23", "52998224725", ServicoEstacionamento.agora());
            conferir("CT10 CPF não confere", false);
        } catch (ExcecaoDadosInvalidos ex) {
            conferir("CT10 CPF não confere", true);
        } catch (Exception ex) {
            conferir("CT10 CPF não confere", false);
        }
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
                    ServicoTarifa.calcularPermanencia(c, minutos[i]).toPlainString().equals(esperados[i]));
        }
    }

    private static void testarRelatorios() {
        LocalDate hoje = LocalDate.now();
        try {
            Sistema.relatorios().validarPeriodo(hoje, hoje.minusDays(1));
            conferir("Período invertido", false);
        } catch (ExcecaoDadosInvalidos ex) {
            conferir("Período invertido", true);
        } catch (Exception ex) {
            conferir("Período invertido", false);
        }
    }

    private static void testarLotacao() throws Exception {
        Sistema.demonstracao().lotarEstacionamento();
        conferir("CT09 sem vagas", Sistema.estacionamento().listarVagasLivres().isEmpty());
        try {
            Sistema.estacionamento().registrarEntrada(new Veiculo("MNO5678", "Uno", "Vermelho", "52998224725"), null);
            conferir("CT09 lotação bloqueia", false);
        } catch (ExcecaoEstacionamentoLotado e) {
            conferir("CT09 lotação bloqueia", e.getMessage().startsWith("Estacionamento cheio"));
        }
    }

    /** Os dados ficam só em memória: "Restaurar dados" (Sistema.iniciar) volta à demonstração. */
    private static void testarRestauracao() {
        Sistema.iniciar();
        conferir("Restaurar volta aos 8 clientes", Sistema.clientes().listarClientes().size() == 8);
        conferir("Restaurar volta aos 4 estacionados", Sistema.estacionamento().listarAtivas().size() == 4);
        conferir("Restaurar libera as vagas", Sistema.estacionamento().listarVagasLivres().size() == 16);
        conferir("Cliente de teste descartado", Sistema.clientes().buscarCliente("52998224725") == null);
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

}
