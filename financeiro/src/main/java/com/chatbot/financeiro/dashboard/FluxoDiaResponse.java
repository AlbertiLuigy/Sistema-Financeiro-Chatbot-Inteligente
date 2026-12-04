package com.chatbot.financeiro.dashboard;

import java.math.BigDecimal;
import java.time.LocalDate;

public record FluxoDiaResponse(
        LocalDate data,
        BigDecimal entradas,
        BigDecimal saidas,
        BigDecimal saldoDia,
        BigDecimal saldoAcumulado
) {
}
