package com.chatbot.financeiro.lancamento;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.chatbot.financeiro.security.UsuarioAutenticado;

@RestController
@RequestMapping("/api/lancamentos")
public class LancamentoController {

    private final LancamentoService lancamentoService;

    public LancamentoController(LancamentoService lancamentoService) {
        this.lancamentoService = lancamentoService;
    }

    @PostMapping
    public ResponseEntity<?> criar(
            @AuthenticationPrincipal UsuarioAutenticado usuario,
            @RequestBody LancamentoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(lancamentoService.criar(usuario.getId(), request));
    }

    @GetMapping
    public ResponseEntity<?> listarPorUsuario(
            @AuthenticationPrincipal UsuarioAutenticado usuario,
            @RequestParam(required = false) TipoLancamento tipo,
            @RequestParam(required = false) StatusLancamento status
    ) {
        return ResponseEntity.ok(lancamentoService.listarPorUsuario(usuario.getId(), tipo, status));
    }

    @GetMapping("/periodo")
    public ResponseEntity<?> listarPorPeriodo(
            @AuthenticationPrincipal UsuarioAutenticado usuario,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim
    ) {
        return ResponseEntity.ok(lancamentoService.listarPorPeriodo(usuario.getId(), inicio, fim));
    }

    @GetMapping("/resumo")
    public ResponseEntity<?> resumoPeriodo(
            @AuthenticationPrincipal UsuarioAutenticado usuario,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim
    ) {
        return ResponseEntity.ok(lancamentoService.calcularResumoPeriodo(usuario.getId(), inicio, fim));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> buscarPorId(
            @AuthenticationPrincipal UsuarioAutenticado usuario,
            @PathVariable Integer id) {
        return ResponseEntity.ok(lancamentoService.buscarPorId(usuario.getId(), id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> atualizar(
            @AuthenticationPrincipal UsuarioAutenticado usuario,
            @PathVariable Integer id,
            @RequestBody LancamentoRequest request
    ) {
        return ResponseEntity.ok(lancamentoService.atualizar(usuario.getId(), id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> excluir(
            @AuthenticationPrincipal UsuarioAutenticado usuario,
            @PathVariable Integer id) {
        lancamentoService.excluir(usuario.getId(), id);
        return ResponseEntity.noContent().build();
    }
}
