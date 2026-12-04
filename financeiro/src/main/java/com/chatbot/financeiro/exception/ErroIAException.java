package com.chatbot.financeiro.exception;

import org.springframework.http.HttpStatus;

import com.google.genai.errors.ApiException;
import com.google.genai.errors.GenAiIOException;

/**
 * Representa uma falha ao conversar com o provedor de IA.
 * Carrega o status HTTP, um código interno, uma mensagem amigável e o detalhe técnico do erro.
 */
public class ErroIAException extends RuntimeException {

    private final HttpStatus status;
    private final String codigo;
    private final String mensagemAmigavel;
    private final String detalhe;

    private ErroIAException(HttpStatus status, String codigo, String mensagemAmigavel, String detalhe) {
        super(mensagemAmigavel);
        this.status = status;
        this.codigo = codigo;
        this.mensagemAmigavel = mensagemAmigavel;
        this.detalhe = detalhe;
    }

    public HttpStatus getStatus() {
        return status;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getMensagemAmigavel() {
        return mensagemAmigavel;
    }

    public String getDetalhe() {
        return detalhe;
    }

    /**
     * Traduz qualquer exceção lançada pela camada de IA em um erro amigável e identificável.
     * O cliente do Google (google-genai) pode envolver a causa em exceções genéricas,
     * por isso procuramos o erro real percorrendo a cadeia de causas.
     */
    public static ErroIAException traduzir(Throwable causa) {
        ApiException api = buscarCausa(causa, ApiException.class);
        if (api != null) {
            int code = api.code();
            String status = api.status();
            String detalhe = "ApiException [HTTP " + code + " " + status + "]: " + api.message();
            return mapearApi(code, detalhe);
        }

        GenAiIOException erroConexao = buscarCausa(causa, GenAiIOException.class);
        if (erroConexao != null) {
            return new ErroIAException(
                    HttpStatus.BAD_GATEWAY,
                    "IA_FALHA_CONEXAO",
                    "Não foi possível conectar ao serviço de IA. Verifique sua conexão e tente novamente.",
                    "GenAiIOException: " + erroConexao.getMessage());
        }

        return new ErroIAException(
                HttpStatus.BAD_GATEWAY,
                "IA_ERRO",
                "Ocorreu um erro inesperado ao consultar o assistente de IA. Tente novamente em instantes.",
                causa.getClass().getName() + ": " + causa.getMessage());
    }

    private static ErroIAException mapearApi(int code, String detalhe) {
        return switch (code) {
            case 429 -> new ErroIAException(
                    HttpStatus.TOO_MANY_REQUESTS,
                    "IA_LIMITE_EXCEDIDO",
                    "Limite de uso da IA atingido. Aguarde alguns instantes e tente novamente.",
                    detalhe);
            case 503 -> new ErroIAException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "IA_INDISPONIVEL",
                    "O assistente de IA está temporariamente indisponível (alta demanda). Tente novamente em instantes.",
                    detalhe);
            case 404 -> new ErroIAException(
                    HttpStatus.BAD_GATEWAY,
                    "IA_MODELO_INDISPONIVEL",
                    "O modelo de IA configurado não está disponível. Verifique a propriedade 'spring.ai.google.genai.chat.model'.",
                    detalhe);
            case 401, 403 -> new ErroIAException(
                    HttpStatus.BAD_GATEWAY,
                    "IA_CREDENCIAL_INVALIDA",
                    "Falha de autenticação com o serviço de IA. Verifique a API key configurada.",
                    detalhe);
            case 400 -> new ErroIAException(
                    HttpStatus.BAD_GATEWAY,
                    "IA_REQUISICAO_INVALIDA",
                    "A requisição enviada ao serviço de IA é inválida.",
                    detalhe);
            default -> new ErroIAException(
                    HttpStatus.BAD_GATEWAY,
                    "IA_ERRO_SERVIDOR",
                    "O serviço de IA retornou um erro inesperado. Tente novamente em instantes.",
                    detalhe);
        };
    }

    private static <T extends Throwable> T buscarCausa(Throwable origem, Class<T> tipo) {
        Throwable atual = origem;
        while (atual != null) {
            if (tipo.isInstance(atual)) {
                return tipo.cast(atual);
            }
            if (atual.getCause() == atual) {
                break;
            }
            atual = atual.getCause();
        }
        return null;
    }
}
