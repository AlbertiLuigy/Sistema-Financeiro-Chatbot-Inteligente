package com.chatbot.financeiro.chat;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.chatbot.financeiro.security.UsuarioAutenticado;

@RestController
@RequestMapping("/api/chat")
public class ChatController {
    
    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    public record ChatRequest(String sessaoId, String conteudo) {}

    @PostMapping("/mensagens")
    public ResponseEntity<?> enviarMensagem(
            @AuthenticationPrincipal UsuarioAutenticado usuario,
            @RequestBody ChatRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(chatService.enviarMensagem(usuario.getId(), request.sessaoId(), request.conteudo()));
    }

    @GetMapping("/sessao/{sessaoId}")
    public ResponseEntity<?> buscarHistorico(
            @AuthenticationPrincipal UsuarioAutenticado usuario,
            @PathVariable String sessaoId
    ) {
        return ResponseEntity.ok(chatService.buscarHistoricoSessao(usuario.getId(), sessaoId));
    }

    @GetMapping
    public ResponseEntity<?> listarPorUsuario(@AuthenticationPrincipal UsuarioAutenticado usuario) {
        return ResponseEntity.ok(chatService.listarPorUsuario(usuario.getId()));
    }
}
