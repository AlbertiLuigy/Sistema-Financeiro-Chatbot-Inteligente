package com.chatbot.financeiro.notificacao;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Service;

import com.chatbot.financeiro.lancamento.Lancamento;
import com.chatbot.financeiro.lancamento.LancamentoRepository;
import com.chatbot.financeiro.lancamento.StatusLancamento;

@Service
public class NotificacaoService {

    /** Janela de antecedência (em dias) para avisar sobre vencimentos próximos. */
    private static final int DIAS_ALERTA = 7;

    private final LancamentoRepository lancamentoRepository;

    public NotificacaoService(LancamentoRepository lancamentoRepository) {
        this.lancamentoRepository = lancamentoRepository;
    }

    /**
     * Lançamentos pendentes (a pagar e a receber) vencidos ou que vencem nos próximos dias.
     */
    public List<NotificacaoResponse> listarPendentesProximos(Integer userId) {
        LocalDate hoje = LocalDate.now();
        LocalDate limite = hoje.plusDays(DIAS_ALERTA);

        return lancamentoRepository.findByUserIdAndStatus(userId, StatusLancamento.PENDENTE)
                .stream()
                .filter(l -> l.getDataVencimento() != null && !l.getDataVencimento().isAfter(limite))
                .sorted(Comparator.comparing(Lancamento::getDataVencimento))
                .map(l -> new NotificacaoResponse(
                        l.getId(),
                        l.getDescricao(),
                        l.getCategoria().getNome(),
                        l.getTipo(),
                        l.getValor(),
                        l.getDataVencimento(),
                        ChronoUnit.DAYS.between(hoje, l.getDataVencimento()),
                        l.getDataVencimento().isBefore(hoje)
                ))
                .toList();
    }
}
