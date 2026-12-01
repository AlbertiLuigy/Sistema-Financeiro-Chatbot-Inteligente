package com.chatbot.financeiro.lancamento;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record LancamentoResponse(Integer id,
        Integer userId,
        Integer categoriaId,
        String categoriaNome,
        String descricao,
        BigDecimal valor,
        TipoLancamento tipo,
        StatusLancamento status,
        LocalDate dataVencimento,
        LocalDate dataPagamento,
        Boolean recorrente,
        LocalDateTime criadoEm) {

            public static LancamentoResponse fromEntity(Lancamento lancamento) {
        return new LancamentoResponse(
                lancamento.getId(),
                lancamento.getUser().getId(),
                lancamento.getCategoria().getId(),
                lancamento.getCategoria().getNome(),
                lancamento.getDescricao(),
                lancamento.getValor(),
                lancamento.getTipo(),
                lancamento.getStatus(),
                lancamento.getDataVencimento(),
                lancamento.getDataPagamento(),
                lancamento.getRecorrente(),
                lancamento.getCriadoEm()
        );
    }
    
}
