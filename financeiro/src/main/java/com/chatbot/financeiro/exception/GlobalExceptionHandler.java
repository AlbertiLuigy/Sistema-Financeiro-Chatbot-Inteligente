package com.chatbot.financeiro.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MissingPathVariableException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import jakarta.servlet.http.HttpServletRequest;

/**
 * Tratamento centralizado de erros da API.
 * Converte qualquer exceção em uma {@link ErroResponse} padronizada, com uma
 * mensagem amigável e um código que identifica exatamente qual foi o erro.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ResponseEntity<ErroResponse> tratarRecursoNaoEncontrado(RecursoNaoEncontradoException ex, HttpServletRequest req) {
        return responder(HttpStatus.NOT_FOUND, "NAO_ENCONTRADO", ex.getMessage(), ex, req);
    }

    @ExceptionHandler(AcessoNegadoException.class)
    public ResponseEntity<ErroResponse> tratarAcessoNegado(AcessoNegadoException ex, HttpServletRequest req) {
        return responder(HttpStatus.FORBIDDEN, "ACESSO_NEGADO", ex.getMessage(), ex, req);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErroResponse> tratarRegraDeNegocio(IllegalArgumentException ex, HttpServletRequest req) {
        return responder(HttpStatus.BAD_REQUEST, "REGRA_NEGOCIO", ex.getMessage(), ex, req);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErroResponse> tratarCorpoInvalido(HttpMessageNotReadableException ex, HttpServletRequest req) {
        return responder(HttpStatus.BAD_REQUEST, "CORPO_INVALIDO",
                "O corpo da requisição está ausente ou mal formatado (JSON inválido).", ex, req);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErroResponse> tratarParametroInvalido(MethodArgumentTypeMismatchException ex, HttpServletRequest req) {
        String detalhe = "Parâmetro '" + ex.getName() + "' com valor '" + ex.getValue() + "' é inválido.";
        return responder(HttpStatus.BAD_REQUEST, "PARAMETRO_INVALIDO",
                "Um dos parâmetros enviados é inválido.", detalhe, req);
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ErroResponse> tratarParametroObrigatorio(MissingServletRequestParameterException ex, HttpServletRequest req) {
        return responder(HttpStatus.BAD_REQUEST, "PARAMETRO_OBRIGATORIO",
                "O parâmetro obrigatório '" + ex.getParameterName() + "' não foi informado.", ex, req);
    }

    @ExceptionHandler(MissingPathVariableException.class)
    public ResponseEntity<ErroResponse> tratarVariavelDeRotaAusente(MissingPathVariableException ex, HttpServletRequest req) {
        String detalhe = "A variável de rota '" + ex.getVariableName() + "' é esperada pelo método, "
                + "mas não está declarada no mapeamento da URL '" + req.getRequestURI() + "'.";
        return responder(HttpStatus.INTERNAL_SERVER_ERROR, "ROTA_INVALIDA",
                "A rota acessada está configurada incorretamente no servidor.", detalhe, req);
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErroResponse> tratarMetodoNaoSuportado(HttpRequestMethodNotSupportedException ex, HttpServletRequest req) {
        return responder(HttpStatus.METHOD_NOT_ALLOWED, "METODO_NAO_SUPORTADO", ex.getMessage(), ex, req);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErroResponse> tratarRotaNaoEncontrada(NoResourceFoundException ex, HttpServletRequest req) {
        return responder(HttpStatus.NOT_FOUND, "ROTA_NAO_ENCONTRADA",
                "O recurso solicitado não existe.", ex, req);
    }

    @ExceptionHandler(ErroIAException.class)
    public ResponseEntity<ErroResponse> tratarErroIA(ErroIAException ex, HttpServletRequest req) {
        log.error("Erro de IA [{}] em {}: {}", ex.getCodigo(), req.getRequestURI(), ex.getDetalhe());
        ErroResponse corpo = ErroResponse.de(ex.getStatus(), ex.getCodigo(), ex.getMensagemAmigavel(), ex.getDetalhe(), req.getRequestURI());
        return ResponseEntity.status(ex.getStatus()).body(corpo);
    }

    @ExceptionHandler(DisabledException.class)
    public ResponseEntity<ErroResponse> tratarUsuarioInativo(DisabledException ex, HttpServletRequest req) {
        return responder(HttpStatus.UNAUTHORIZED, "USUARIO_INATIVO",
                "Este usuário está inativo. Entre em contato com o suporte.", ex, req);
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErroResponse> tratarAutenticacao(AuthenticationException ex, HttpServletRequest req) {
        return responder(HttpStatus.UNAUTHORIZED, "CREDENCIAIS_INVALIDAS",
                "E-mail ou senha inválidos.", ex, req);
    }

    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<ErroResponse> tratarErroBanco(DataAccessException ex, HttpServletRequest req) {
        return responder(HttpStatus.INTERNAL_SERVER_ERROR, "ERRO_BANCO",
                "Ocorreu um erro ao acessar o banco de dados. Tente novamente.", ex, req);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErroResponse> tratarErroInesperado(Exception ex, HttpServletRequest req) {
        return responder(HttpStatus.INTERNAL_SERVER_ERROR, "ERRO_INTERNO",
                "Ocorreu um erro inesperado. Tente novamente em instantes.", ex, req);
    }

    private ResponseEntity<ErroResponse> responder(HttpStatus status, String codigo, String mensagem, Throwable ex, HttpServletRequest req) {
        String detalhe = ex.getClass().getSimpleName() + ": " + ex.getMessage();
        return responder(status, codigo, mensagem, detalhe, req);
    }

    private ResponseEntity<ErroResponse> responder(HttpStatus status, String codigo, String mensagem, String detalhe, HttpServletRequest req) {
        log.error("Erro [{}] em {}: {}", codigo, req.getRequestURI(), detalhe);
        ErroResponse corpo = ErroResponse.de(status, codigo, mensagem, detalhe, req.getRequestURI());
        return ResponseEntity.status(status).body(corpo);
    }
}
