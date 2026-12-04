package com.chatbot.financeiro.dashboard;

import java.util.List;

public record ResumoMensalResponse(
        Integer ano,
        Integer mes,
        ResumoResponse resumo,
        List<CategoriaTotalResponse> porCategoria
) {
}
