package com.chatbot.financeiro.notificacao;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.chatbot.financeiro.lancamento.TipoLancamento;

/**
 * Alerta de lançamento pendente próximo do vencimento (a pagar ou a receber).
 */
public record NotificacaoResponse(
        Integer id,
        String descricao,
        String categoriaNome,
        TipoLancamento tipo,
        BigDecimal valor,
        LocalDate dataVencimento,
        long diasRestantes,
        boolean atrasado
) {
}
