package com.chatbot.financeiro.exception;

/**
 * Lançada quando um recurso solicitado não é encontrado (HTTP 404).
 */
public class RecursoNaoEncontradoException extends RuntimeException {

    public RecursoNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
