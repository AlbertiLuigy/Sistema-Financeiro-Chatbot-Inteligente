package com.chatbot.financeiro.exception;

import java.time.Instant;

import org.springframework.http.HttpStatus;

/**
 * Estrutura padronizada de resposta de erro da API.
 *
 * @param timestamp momento em que o erro ocorreu
 * @param status    código HTTP retornado
 * @param codigo    código interno que identifica exatamente o tipo do erro
 * @param mensagem  mensagem amigável para exibição ao usuário
 * @param detalhe   detalhe técnico para saber exatamente qual foi o erro
 * @param caminho   caminho da requisição que gerou o erro
 */
public record ErroResponse(
        Instant timestamp,
        int status,
        String codigo,
        String mensagem,
        String detalhe,
        String caminho
) {

    public static ErroResponse de(HttpStatus status, String codigo, String mensagem, String detalhe, String caminho) {
        return new ErroResponse(Instant.now(), status.value(), codigo, mensagem, detalhe, caminho);
    }
}
