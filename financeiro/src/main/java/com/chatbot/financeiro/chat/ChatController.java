package com.chatbot.financeiro.chat;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users/{userId}/chat")
public class ChatController {
    
    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    public record ChatRequest(String sessaoId, String conteudo) {}

    @PostMapping("/mensagens")
    public ResponseEntity<?> enviarMensagem(
            @PathVariable Integer userId,
            @RequestBody ChatRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(chatService.enviarMensagem(userId, request.sessaoId(), request.conteudo()));
    }

    @GetMapping("/sessao/{sessaoId}")
    public ResponseEntity<?> buscarHistorico(
            @PathVariable Integer userId,
            @PathVariable String sessaoId
    ) {
        return ResponseEntity.ok(chatService.buscarHistoricoSessao(userId, sessaoId));
    }

    @GetMapping
    public ResponseEntity<?> listarPorUsuario(@PathVariable Integer userId) {
        return ResponseEntity.ok(chatService.listarPorUsuario(userId));
    }
}
