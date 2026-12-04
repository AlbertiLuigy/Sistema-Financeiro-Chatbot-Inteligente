package com.chatbot.financeiro.dashboard;

import java.util.List;

public record ResumoAnualResponse(
        Integer ano,
        ResumoResponse total,
        List<ResumoMensalResponse> meses
) {
}
