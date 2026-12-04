package com.chatbot.financeiro.dashboard;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.chatbot.financeiro.lancamento.Lancamento;
import com.chatbot.financeiro.lancamento.LancamentoRepository;
import com.chatbot.financeiro.lancamento.StatusLancamento;
import com.chatbot.financeiro.lancamento.TipoLancamento;
import com.chatbot.financeiro.user.UserService;

@Service
public class DashboardService {

    private static final BigDecimal ZERO = BigDecimal.ZERO;

    private final LancamentoRepository lancamentoRepository;
    private final UserService userService;

    public DashboardService(LancamentoRepository lancamentoRepository, UserService userService) {
        this.lancamentoRepository = lancamentoRepository;
        this.userService = userService;
    }

    public ResumoMensalResponse resumoMensal(Integer userId, Integer ano, Integer mes) {
        userService.buscarEntidadePorId(userId);

        YearMonth periodo = YearMonth.of(ano, mes);
        LocalDate inicio = periodo.atDay(1);
        LocalDate fim = periodo.atEndOfMonth();

        List<Lancamento> lancamentos =
                lancamentoRepository.findByUserIdAndDataVencimentoBetween(userId, inicio, fim);

        return new ResumoMensalResponse(ano, mes, calcularResumo(lancamentos), agruparPorCategoria(lancamentos));
    }

    public ResumoAnualResponse resumoAnual(Integer userId, Integer ano) {
        userService.buscarEntidadePorId(userId);

        LocalDate inicio = LocalDate.of(ano, 1, 1);
        LocalDate fim = LocalDate.of(ano, 12, 31);
        List<Lancamento> lancamentosAno =
                lancamentoRepository.findByUserIdAndDataVencimentoBetween(userId, inicio, fim);

        List<ResumoMensalResponse> meses = new java.util.ArrayList<>();
        for (int mes = 1; mes <= 12; mes++) {
            int mesAtual = mes;
            List<Lancamento> doMes = lancamentosAno.stream()
                    .filter(l -> l.getDataVencimento().getMonthValue() == mesAtual)
                    .toList();
            meses.add(new ResumoMensalResponse(ano, mesAtual, calcularResumo(doMes), agruparPorCategoria(doMes)));
        }

        return new ResumoAnualResponse(ano, calcularResumo(lancamentosAno), meses);
    }

    public FluxoCaixaResponse fluxoCaixa(Integer userId, LocalDate inicio, LocalDate fim) {
        userService.buscarEntidadePorId(userId);

        if (inicio == null || fim == null) {
            throw new IllegalArgumentException("As datas de início e fim são obrigatórias.");
        }
        if (fim.isBefore(inicio)) {
            throw new IllegalArgumentException("A data final não pode ser anterior à data inicial.");
        }

        // Saldo inicial = saldo realizado (apenas PAGO) de tudo o que ocorreu antes do período.
        List<Lancamento> pagosAnteriores = lancamentoRepository
                .findByUserIdAndStatusAndDataPagamentoBefore(userId, StatusLancamento.PAGO, inicio);
        BigDecimal saldoInicial = ZERO;
        for (Lancamento item : pagosAnteriores) {
            saldoInicial = saldoInicial.add(valorComSinal(item));
        }

        // Movimentações efetivadas (PAGO) dentro do período, agrupadas por dia de pagamento.
        List<Lancamento> pagosPeriodo = lancamentoRepository
                .findByUserIdAndStatusAndDataPagamentoBetween(userId, StatusLancamento.PAGO, inicio, fim);

        Map<LocalDate, BigDecimal> entradasPorDia = new LinkedHashMap<>();
        Map<LocalDate, BigDecimal> saidasPorDia = new LinkedHashMap<>();
        for (Lancamento item : pagosPeriodo) {
            LocalDate dia = item.getDataPagamento();
            if (item.getTipo() == TipoLancamento.RECEITA) {
                entradasPorDia.merge(dia, item.getValor(), BigDecimal::add);
            } else {
                saidasPorDia.merge(dia, item.getValor(), BigDecimal::add);
            }
        }

        List<FluxoDiaResponse> dias = new java.util.ArrayList<>();
        BigDecimal totalEntradas = ZERO;
        BigDecimal totalSaidas = ZERO;
        BigDecimal saldoAcumulado = saldoInicial;

        for (LocalDate dia = inicio; !dia.isAfter(fim); dia = dia.plusDays(1)) {
            BigDecimal entradas = entradasPorDia.getOrDefault(dia, ZERO);
            BigDecimal saidas = saidasPorDia.getOrDefault(dia, ZERO);
            BigDecimal saldoDia = entradas.subtract(saidas);

            totalEntradas = totalEntradas.add(entradas);
            totalSaidas = totalSaidas.add(saidas);
            saldoAcumulado = saldoAcumulado.add(saldoDia);

            dias.add(new FluxoDiaResponse(dia, entradas, saidas, saldoDia, saldoAcumulado));
        }

        // Previsão: saldo atual + pendências (a receber - a pagar) com vencimento no período.
        List<Lancamento> pendentes = lancamentoRepository
                .findByUserIdAndStatusAndDataVencimentoBetween(userId, StatusLancamento.PENDENTE, inicio, fim);
        BigDecimal receitasPendentes = ZERO;
        BigDecimal despesasPendentes = ZERO;
        for (Lancamento item : pendentes) {
            if (item.getTipo() == TipoLancamento.RECEITA) {
                receitasPendentes = receitasPendentes.add(item.getValor());
            } else {
                despesasPendentes = despesasPendentes.add(item.getValor());
            }
        }
        BigDecimal previsaoSaldo = saldoAcumulado.add(receitasPendentes).subtract(despesasPendentes);

        return new FluxoCaixaResponse(
                inicio,
                fim,
                saldoInicial,
                totalEntradas,
                totalSaidas,
                saldoAcumulado,
                previsaoSaldo,
                dias
        );
    }

    private ResumoResponse calcularResumo(List<Lancamento> lancamentos) {
        BigDecimal totalReceitas = ZERO;
        BigDecimal totalDespesas = ZERO;
        BigDecimal receitasRealizadas = ZERO;
        BigDecimal despesasRealizadas = ZERO;
        BigDecimal receitasPendentes = ZERO;
        BigDecimal despesasPendentes = ZERO;

        for (Lancamento item : lancamentos) {
            if (item.getStatus() == StatusLancamento.CANCELADO) {
                continue;
            }

            boolean receita = item.getTipo() == TipoLancamento.RECEITA;
            boolean pago = item.getStatus() == StatusLancamento.PAGO;

            if (receita) {
                totalReceitas = totalReceitas.add(item.getValor());
                if (pago) {
                    receitasRealizadas = receitasRealizadas.add(item.getValor());
                } else {
                    receitasPendentes = receitasPendentes.add(item.getValor());
                }
            } else {
                totalDespesas = totalDespesas.add(item.getValor());
                if (pago) {
                    despesasRealizadas = despesasRealizadas.add(item.getValor());
                } else {
                    despesasPendentes = despesasPendentes.add(item.getValor());
                }
            }
        }

        BigDecimal saldo = totalReceitas.subtract(totalDespesas);
        BigDecimal saldoRealizado = receitasRealizadas.subtract(despesasRealizadas);
        BigDecimal saldoPrevisto = saldoRealizado.add(receitasPendentes).subtract(despesasPendentes);

        return new ResumoResponse(
                totalReceitas,
                totalDespesas,
                saldo,
                receitasRealizadas,
                despesasRealizadas,
                saldoRealizado,
                receitasPendentes,
                despesasPendentes,
                saldoPrevisto
        );
    }

    private List<CategoriaTotalResponse> agruparPorCategoria(List<Lancamento> lancamentos) {
        Map<Integer, CategoriaTotalResponse> acumulado = new LinkedHashMap<>();

        for (Lancamento item : lancamentos) {
            if (item.getStatus() == StatusLancamento.CANCELADO) {
                continue;
            }
            Integer categoriaId = item.getCategoria().getId();
            CategoriaTotalResponse atual = acumulado.get(categoriaId);
            BigDecimal total = (atual != null ? atual.total() : ZERO).add(item.getValor());
            acumulado.put(categoriaId, new CategoriaTotalResponse(
                    categoriaId,
                    item.getCategoria().getNome(),
                    item.getTipo(),
                    total
            ));
        }

        return List.copyOf(acumulado.values());
    }

    private BigDecimal valorComSinal(Lancamento item) {
        return item.getTipo() == TipoLancamento.RECEITA ? item.getValor() : item.getValor().negate();
    }
}
