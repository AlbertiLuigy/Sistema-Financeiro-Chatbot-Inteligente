package com.chatbot.financeiro.security;

public record TokenResponse(
        String token,
        String tipo,
        long expiraEmMs,
        Integer userId,
        String email
) {
}
