package com.chatbot.financeiro.user;

import java.math.BigDecimal;
import java.time.LocalDate;

public record UserUpdateRequest(
        TipoPessoa tipoPessoa,
        String nomeOuRazao,
        String documento,
        String email,
        LocalDate dataNascimento,
        String senha,
        BigDecimal rendaOuFaturamento,
        String cep,
        Boolean ativo
) {}
