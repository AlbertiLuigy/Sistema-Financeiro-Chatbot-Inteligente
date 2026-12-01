package com.chatbot.financeiro.user;

import java.math.BigDecimal;
import java.time.LocalDate;

public record UserCreateRequest(TipoPessoa tipoPessoa,
        String nomeOuRazao,
        String documento,
        LocalDate dataNascimento,
        String email,
        String senha,
        BigDecimal rendaOuFaturamento,
        String cep) {
    
}
