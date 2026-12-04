package com.chatbot.financeiro.lancamento;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

@RestController
@RequestMapping("/api/lancamentos")
public class LancamentoController {

    private final LancamentoService lancamentoService;

    public LancamentoController(LancamentoService lancamentoService) {
        this.lancamentoService = lancamentoService;
    }

    @PostMapping
    public ResponseEntity<?> criar(@PathVariable Integer userId, @RequestBody LancamentoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(lancamentoService.criar(userId, request));
    }

    @GetMapping
    public ResponseEntity<?> listarPorUsuario(
            @PathVariable Integer userId,
            @RequestParam(required = false) TipoLancamento tipo,
            @RequestParam(required = false) StatusLancamento status
    ) {
        return ResponseEntity.ok(lancamentoService.listarPorUsuario(userId, tipo, status));
    }

    @GetMapping("/periodo")
    public ResponseEntity<?> listarPorPeriodo(
            @PathVariable Integer userId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim
    ) {
        return ResponseEntity.ok(lancamentoService.listarPorPeriodo(userId, inicio, fim));
    }

    @GetMapping("/resumo")
    public ResponseEntity<?> resumoPeriodo(
            @PathVariable Integer userId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim
    ) {
        return ResponseEntity.ok(lancamentoService.calcularResumoPeriodo(userId, inicio, fim));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> buscarPorId(@PathVariable Integer userId, @PathVariable Integer id) {
        return ResponseEntity.ok(lancamentoService.buscarPorId(userId, id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> atualizar(
            @PathVariable Integer userId,
            @PathVariable Integer id,
            @RequestBody LancamentoRequest request
    ) {
        return ResponseEntity.ok(lancamentoService.atualizar(userId, id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> excluir(@PathVariable Integer userId, @PathVariable Integer id) {
        lancamentoService.excluir(userId, id);
        return ResponseEntity.noContent().build();
    }
}
