package com.chatbot.financeiro.dashboard;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record FluxoCaixaResponse(
        LocalDate inicio,
        LocalDate fim,
        BigDecimal saldoInicial,
        BigDecimal totalEntradas,
        BigDecimal totalSaidas,
        BigDecimal saldoAtual,
        BigDecimal previsaoSaldo,
        List<FluxoDiaResponse> dias
) {
}
