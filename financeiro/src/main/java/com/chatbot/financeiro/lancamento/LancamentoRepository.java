package com.chatbot.financeiro.lancamento;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface LancamentoRepository extends JpaRepository<Lancamento, Integer> {

    List<Lancamento> findByUserId(Integer userId);

    List<Lancamento> findByUserIdAndTipo(Integer userId, TipoLancamento tipo);

    List<Lancamento> findByUserIdAndStatus(Integer userId, StatusLancamento status);

    List<Lancamento> findByUserIdAndDataVencimentoBetween(
            Integer userId,
            LocalDate inicio,
            LocalDate fim
    );

    // Lançamentos de um período filtrados por status (usado para previsão e resumo realizado)
    List<Lancamento> findByUserIdAndStatusAndDataVencimentoBetween(
            Integer userId,
            StatusLancamento status,
            LocalDate inicio,
            LocalDate fim
    );

    // Lançamentos pagos por data de pagamento (usado no fluxo de caixa diário)
    List<Lancamento> findByUserIdAndStatusAndDataPagamentoBetween(
            Integer userId,
            StatusLancamento status,
            LocalDate inicio,
            LocalDate fim
    );

    // Lançamentos pagos antes de uma data (usado para calcular o saldo inicial do fluxo de caixa)
    List<Lancamento> findByUserIdAndStatusAndDataPagamentoBefore(
            Integer userId,
            StatusLancamento status,
            LocalDate data
    );
}
