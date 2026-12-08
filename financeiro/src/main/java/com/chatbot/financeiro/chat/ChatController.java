package com.chatbot.financeiro.chat;

import java.nio.charset.StandardCharsets;

import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyEmitter;

import com.chatbot.financeiro.security.UsuarioAutenticado;

import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    public record ChatRequest(String sessaoId, String conteudo) {}

    /** Chat por texto. Responde em streaming (texto puro) para reduzir a espera percebida. */
    @PostMapping(value = "/mensagens", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.TEXT_PLAIN_VALUE)
    public ResponseBodyEmitter enviarMensagem(
            @AuthenticationPrincipal UsuarioAutenticado usuario,
            @RequestBody ChatRequest request
    ) {
        return transmitir(chatService.enviarMensagemStream(usuario.getId(), request.sessaoId(), request.conteudo(), null));
    }

    /** Chat com arquivo (foto ou PDF). */
    @PostMapping(value = "/mensagens", consumes = MediaType.MULTIPART_FORM_DATA_VALUE, produces = MediaType.TEXT_PLAIN_VALUE)
    public ResponseBodyEmitter enviarMensagemComArquivo(
            @AuthenticationPrincipal UsuarioAutenticado usuario,
            @RequestParam String sessaoId,
            @RequestParam(required = false) String conteudo,
            @RequestParam(required = false) MultipartFile arquivo
    ) {
        return transmitir(chatService.enviarMensagemStream(usuario.getId(), sessaoId, conteudo, arquivo));
    }

    private ResponseBodyEmitter transmitir(Flux<String> fluxo) {
        ResponseBodyEmitter emitter = new ResponseBodyEmitter(180000L);
        fluxo.subscribe(
                trecho -> {
                    try {
                        emitter.send(trecho.getBytes(StandardCharsets.UTF_8));
                    } catch (Exception ex) {
                        emitter.completeWithError(ex);
                    }
                },
                emitter::completeWithError,
                emitter::complete
        );
        return emitter;
    }

    @GetMapping("/sessao/{sessaoId}")
    public org.springframework.http.ResponseEntity<?> buscarHistorico(
            @AuthenticationPrincipal UsuarioAutenticado usuario,
            @PathVariable String sessaoId
    ) {
        return org.springframework.http.ResponseEntity.ok(chatService.buscarHistoricoSessao(usuario.getId(), sessaoId));
    }

    @GetMapping
    public org.springframework.http.ResponseEntity<?> listarPorUsuario(@AuthenticationPrincipal UsuarioAutenticado usuario) {
        return org.springframework.http.ResponseEntity.ok(chatService.listarPorUsuario(usuario.getId()));
    }
}
