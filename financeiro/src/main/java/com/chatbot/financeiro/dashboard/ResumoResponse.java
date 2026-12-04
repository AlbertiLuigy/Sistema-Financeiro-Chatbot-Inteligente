package com.chatbot.financeiro.dashboard;

import java.math.BigDecimal;

/**
 * Resumo financeiro de um período.
 * "Ganhos/arrecadado" = receitas (previstas x efetivamente recebidas).
 * "Gastos/perdido" = despesas (previstas x efetivamente pagas).
 */
public record ResumoResponse(
        BigDecimal totalReceitas,
        BigDecimal totalDespesas,
        BigDecimal saldo,
        BigDecimal receitasRealizadas,
        BigDecimal despesasRealizadas,
        BigDecimal saldoRealizado,
        BigDecimal receitasPendentes,
        BigDecimal despesasPendentes,
        BigDecimal saldoPrevisto
) {
}
