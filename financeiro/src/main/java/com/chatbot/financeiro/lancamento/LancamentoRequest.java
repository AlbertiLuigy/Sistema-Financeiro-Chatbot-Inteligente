package com.chatbot.financeiro.lancamento;

import java.math.BigDecimal;
import java.time.LocalDate;

public record LancamentoRequest(
        Integer categoriaId,
        String descricao,
        BigDecimal valor,
        TipoLancamento tipo,
        StatusLancamento status,
        LocalDate dataVencimento,
        LocalDate dataPagamento,
        Boolean recorrente) {
    
}
