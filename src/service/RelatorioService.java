package service;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import exception.ArquivoDadosException;
import exception.DadosInvalidosException;
import model.Cliente;
import model.Movimentacao;
import model.RegistroHistorico;
import model.ResumoPeriodo;
import model.Veiculo;
import repository.ArquivoRepository;
import repository.Csv;
import util.Formatador;

/** Indicadores, histórico e exportações (RF05). */
public class RelatorioService {

    /** Marca que faz o Excel reconhecer o arquivo como UTF-8. */
    private static final String BOM = "﻿";

    private final ArquivoRepository repositorio;

    public RelatorioService(ArquivoRepository repositorio) {
        this.repositorio = repositorio;
    }

    public void validarPeriodo(LocalDate inicio, LocalDate fim) throws DadosInvalidosException {
        if (inicio.isAfter(fim)) {
            throw new DadosInvalidosException("A data inicial não pode ser posterior à data final.");
        }
    }

    /** Entradas contam pela data de entrada; saídas, perdas e faturamento pela data de saída. */
    public ResumoPeriodo resumir(LocalDate inicio, LocalDate fim) {
        int entradas = 0;
        int saidas = 0;
        int perdidos = 0;
        BigDecimal faturamento = BigDecimal.ZERO;
        for (Movimentacao m : repositorio.getDados().getMovimentacoes().values()) {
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
        for (Movimentacao m : repositorio.getDados().getMovimentacoes().values()) {
            if (estaNoPeriodo(m.getEntrada(), inicio, fim) || estaNoPeriodo(m.getSaida(), inicio, fim)) {
                encontradas.add(m);
            }
        }
        encontradas.sort((a, b) -> b.getEntrada().compareTo(a.getEntrada()));
        return encontradas;
    }

    public List<RegistroHistorico> listarHistorico(LocalDate inicio, LocalDate fim) {
        List<RegistroHistorico> encontrados = new ArrayList<>();
        for (RegistroHistorico registro : repositorio.getDados().getHistorico()) {
            if (estaNoPeriodo(registro.getDataHora(), inicio, fim)) {
                encontrados.add(registro);
            }
        }
        Collections.reverse(encontrados);
        return encontrados;
    }

    public List<RegistroHistorico> listarAtividadesRecentes(int quantidade) {
        List<RegistroHistorico> todos = new ArrayList<>(repositorio.getDados().getHistorico());
        Collections.reverse(todos);
        return todos.subList(0, Math.min(quantidade, todos.size()));
    }

    private boolean estaNoPeriodo(LocalDateTime momento, LocalDate inicio, LocalDate fim) {
        if (momento == null) {
            return false;
        }
        LocalDate data = momento.toLocalDate();
        return !data.isBefore(inicio) && !data.isAfter(fim);
    }

    // ------------------------------------------------------------- exportação

    public void exportarMovimentacoesCsv(Path arquivo, List<Movimentacao> movimentacoes)
            throws ArquivoDadosException {
        List<String> linhas = new ArrayList<>();
        linhas.add("Ticket;Placa;Modelo;Cliente;Vaga;Entrada;Saída;Valor;Ticket perdido");
        for (Movimentacao m : movimentacoes) {
            String valor = m.getValor() == null ? "" : m.getValor().toPlainString().replace('.', ',');
            linhas.add(Csv.montarLinha(m.getNumeroTicket(), m.getPlaca(), m.getModelo(), m.getNomeCliente(),
                    m.getCodigoVaga(), Formatador.dataHora(m.getEntrada()),
                    m.estaAtiva() ? "" : Formatador.dataHora(m.getSaida()), valor,
                    m.isTicketPerdido() ? "Sim" : "Não"));
        }
        gravarCsv(arquivo, linhas);
    }

    public void exportarHistoricoCsv(Path arquivo, List<RegistroHistorico> registros) throws ArquivoDadosException {
        List<String> linhas = new ArrayList<>();
        linhas.add("Data e hora;Operação;Identificação;Descrição");
        for (RegistroHistorico r : registros) {
            linhas.add(Csv.montarLinha(Formatador.dataHora(r.getDataHora()), r.getTipo().getDescricao(),
                    r.getIdentificacao(), r.getDescricao()));
        }
        gravarCsv(arquivo, linhas);
    }

    public void exportarClientesCsv(Path arquivo) throws ArquivoDadosException {
        List<String> linhas = new ArrayList<>();
        linhas.add("Nome;CPF;Telefone;E-mail");
        for (Cliente c : repositorio.getDados().getClientes().values()) {
            linhas.add(Csv.montarLinha(c.getNome(), Formatador.cpf(c.getCpf()),
                    Formatador.telefone(c.getTelefone()), c.getEmail()));
        }
        gravarCsv(arquivo, linhas);
    }

    public void exportarVeiculosCsv(Path arquivo) throws ArquivoDadosException {
        List<String> linhas = new ArrayList<>();
        linhas.add("Placa;Modelo;Cor;Cliente");
        for (Veiculo v : repositorio.getDados().getVeiculos().values()) {
            Cliente dono = repositorio.getDados().getClientes().get(v.getCpfCliente());
            linhas.add(Csv.montarLinha(v.getPlaca(), v.getModelo(), v.getCor(), dono == null ? "" : dono.getNome()));
        }
        gravarCsv(arquivo, linhas);
    }

    public void exportarResumoTxt(Path arquivo, LocalDate inicio, LocalDate fim) throws ArquivoDadosException {
        ResumoPeriodo resumo = resumir(inicio, fim);
        salvarTexto(arquivo, repositorio.getDados().getConfiguracao().getNomeEstacionamento() + "\n"
                + "RESUMO DE " + Formatador.data(inicio) + " A " + Formatador.data(fim) + "\n"
                + "----------------------------------------\n"
                + "Entradas:              " + resumo.getEntradas() + "\n"
                + "Saídas:                " + resumo.getSaidas() + "\n"
                + "Tickets perdidos:      " + resumo.getTicketsPerdidos() + "\n"
                + "Faturamento simulado:  " + Formatador.moeda(resumo.getFaturamento()) + "\n");
    }

    private void gravarCsv(Path arquivo, List<String> linhas) throws ArquivoDadosException {
        salvarTexto(arquivo, BOM + String.join("\r\n", linhas) + "\r\n");
    }

    /** Grava um texto em UTF-8 (tickets, recibos e relatórios). */
    public void salvarTexto(Path arquivo, String texto) throws ArquivoDadosException {
        try {
            Files.write(arquivo, texto.getBytes(StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new ArquivoDadosException("Não foi possível salvar o arquivo " + arquivo.getFileName()
                    + ". Verifique a pasta e se ele está aberto em outro programa.", e);
        }
    }
}
