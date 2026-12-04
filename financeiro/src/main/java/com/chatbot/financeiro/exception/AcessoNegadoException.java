package com.chatbot.financeiro.exception;

/**
 * Lançada quando o usuário tenta acessar um recurso que não pertence a ele (HTTP 403).
 */
public class AcessoNegadoException extends RuntimeException {

    public AcessoNegadoException(String mensagem) {
        super(mensagem);
    }
}
