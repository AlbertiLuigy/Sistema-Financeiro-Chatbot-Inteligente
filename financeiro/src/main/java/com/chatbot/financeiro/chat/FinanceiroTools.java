package com.chatbot.financeiro.chat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.springframework.ai.tool.annotation.Tool;

import com.chatbot.financeiro.categoria.CategoriaResponse;
import com.chatbot.financeiro.categoria.CategoriaService;
import com.chatbot.financeiro.lancamento.LancamentoResponse;
import com.chatbot.financeiro.lancamento.LancamentoService;
import com.chatbot.financeiro.lancamento.StatusLancamento;
import com.chatbot.financeiro.lancamento.TipoLancamento;

public class FinanceiroTools {
    
    private final Integer userId;
    private final LancamentoService lancamentoService;
    private final CategoriaService categoriaService;

    public FinanceiroTools(
            Integer userId,
            LancamentoService lancamentoService,
            CategoriaService categoriaService
    ) {
        this.userId = userId;
        this.lancamentoService = lancamentoService;
        this.categoriaService = categoriaService;
    }

    @Tool(description = "Consulta o resumo financeiro (totalReceitas, totalDespesas, pendenteDespesas, saldoPrevisto) do usuário no período informado (formato YYYY-MM-DD).")
    public Map<String, BigDecimal> consultarResumoPeriodo(String dataInicio, String dataFim) {
        LocalDate inicio = (dataInicio == null || dataInicio.isBlank())
                ? LocalDate.now().withDayOfMonth(1)
                : LocalDate.parse(dataInicio);
        LocalDate fim = (dataFim == null || dataFim.isBlank())
                ? LocalDate.now().withDayOfMonth(LocalDate.now().lengthOfMonth())
                : LocalDate.parse(dataFim);

        return lancamentoService.calcularResumoPeriodo(userId, inicio, fim);
    }

    @Tool(description = "Lista os lançamentos financeiros do usuário. Pode filtrar opcionalmente por tipo (RECEITA ou DESPESA) e status (PENDENTE, PAGO ou CANCELADO).")
    public List<LancamentoResponse> listarLancamentos(TipoLancamento tipo, StatusLancamento status) {
        return lancamentoService.listarPorUsuario(userId, tipo, status);
    }

    @Tool(description = "Lista os lançamentos do usuário dentro de um intervalo de datas de vencimento (formato YYYY-MM-DD).")
    public List<LancamentoResponse> listarLancamentosPorPeriodo(String dataInicio, String dataFim) {
        LocalDate inicio = LocalDate.parse(dataInicio);
        LocalDate fim = LocalDate.parse(dataFim);
        return lancamentoService.listarPorPeriodo(userId, inicio, fim);
    }

    @Tool(description = "Lista todas as categorias cadastradas pelo usuário.")
    public List<CategoriaResponse> listarCategorias() {
        return categoriaService.listarPorUsuario(userId, null);
    }
}
