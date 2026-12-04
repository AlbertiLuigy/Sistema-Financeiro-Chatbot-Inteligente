package com.chatbot.financeiro.dashboard;

import java.math.BigDecimal;

import com.chatbot.financeiro.lancamento.TipoLancamento;

public record CategoriaTotalResponse(
        Integer categoriaId,
        String categoria,
        TipoLancamento tipo,
        BigDecimal total
) {
}
