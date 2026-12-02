package servico;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import excecao.ExcecaoDadosInvalidos;
import modelo.Movimentacao;
import modelo.RegistroHistorico;
import modelo.ResumoPeriodo;
import repositorio.BaseDados;

/** Indicadores e histórico por período (RF05). */
public class ServicoRelatorio {

    private final BaseDados dados;

    public ServicoRelatorio(BaseDados dados) {
        this.dados = dados;
    }

    public void validarPeriodo(LocalDate inicio, LocalDate fim) throws ExcecaoDadosInvalidos {
        if (inicio.isAfter(fim)) {
            throw new ExcecaoDadosInvalidos("A data inicial não pode ser posterior à data final.");
        }
    }

    /** Entradas contam pela data de entrada; saídas, perdas e faturamento pela data de saída. */
    public ResumoPeriodo resumir(LocalDate inicio, LocalDate fim) {
        int entradas = 0;
        int saidas = 0;
        int perdidos = 0;
        BigDecimal faturamento = BigDecimal.ZERO;
        for (Movimentacao m : dados.getMovimentacoes().values()) {
            if (estaNoPeriodo(m.getEntrada(), inicio, fim)) {
                entradas++;
            }
            if (estaNoPeriodo(m.getSaida(), inicio, fim)) {
                saidas++;
                faturamento = faturamento.add(m.getValor());
                if (m.isTicketPerdido()) {
                    perdidos++;
                }
            }
        }
        return new ResumoPeriodo(entradas, saidas, perdidos, faturamento);
    }

    /** Movimentações com entrada ou saída no período, da mais recente para a mais antiga. */
    public List<Movimentacao> listarMovimentacoes(LocalDate inicio, LocalDate fim) {
        List<Movimentacao> encontradas = new ArrayList<>();
        for (Movimentacao m : dados.getMovimentacoes().values()) {
            if (estaNoPeriodo(m.getEntrada(), inicio, fim) || estaNoPeriodo(m.getSaida(), inicio, fim)) {
                encontradas.add(m);
            }
        }
        ServicoEstacionamento.ordenarPorEntrada(encontradas, false);
        return encontradas;
    }

    /** Registros do período, do mais recente para o mais antigo. */
    public List<RegistroHistorico> listarHistorico(LocalDate inicio, LocalDate fim) {
        List<RegistroHistorico> historico = dados.getHistorico();
        List<RegistroHistorico> encontrados = new ArrayList<>();
        for (int i = historico.size() - 1; i >= 0; i--) {
            if (estaNoPeriodo(historico.get(i).getDataHora(), inicio, fim)) {
                encontrados.add(historico.get(i));
            }
        }
        return encontrados;
    }

    public List<RegistroHistorico> listarAtividadesRecentes(int quantidade) {
        List<RegistroHistorico> historico = dados.getHistorico();
        List<RegistroHistorico> recentes = new ArrayList<>();
        for (int i = historico.size() - 1; i >= 0 && recentes.size() < quantidade; i--) {
            recentes.add(historico.get(i));
        }
        return recentes;
    }

    private boolean estaNoPeriodo(LocalDateTime momento, LocalDate inicio, LocalDate fim) {
        if (momento == null) {
            return false;
        }
        LocalDate data = momento.toLocalDate();
        return !data.isBefore(inicio) && !data.isAfter(fim);
    }
}
