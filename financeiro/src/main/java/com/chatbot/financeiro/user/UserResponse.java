package com.chatbot.financeiro.user;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record UserResponse(Integer id,
        TipoPessoa tipoPessoa,
        String nomeOuRazao,
        String documento,
        LocalDate dataNascimento,
        String email,
        BigDecimal rendaOuFaturamento,
        String cep,
        Boolean ativo,
        LocalDateTime criadoEm) {

            public static UserResponse fromEntity(User user) {
        return new UserResponse(
                user.getId(),
                user.getTipoPessoa(),
                user.getNomeOuRazao(),
                user.getDocumento(),
                user.getDataNascimento(),
                user.getEmail(),
                user.getRendaOuFaturamento(),
                user.getCep(),
                user.getAtivo(),
                user.getCriadoEm()
        );
    }
    
}
