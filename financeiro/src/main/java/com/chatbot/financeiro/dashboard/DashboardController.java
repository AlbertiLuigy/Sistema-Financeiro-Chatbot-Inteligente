package com.chatbot.financeiro.dashboard;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.chatbot.financeiro.security.UsuarioAutenticado;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/resumo-mensal")
    public ResponseEntity<?> resumoMensal(
            @AuthenticationPrincipal UsuarioAutenticado usuario,
            @RequestParam Integer ano,
            @RequestParam Integer mes) {
        return ResponseEntity.ok(dashboardService.resumoMensal(usuario.getId(), ano, mes));
    }

    @GetMapping("/resumo-anual")
    public ResponseEntity<?> resumoAnual(
            @AuthenticationPrincipal UsuarioAutenticado usuario,
            @RequestParam Integer ano) {
        return ResponseEntity.ok(dashboardService.resumoAnual(usuario.getId(), ano));
    }

    @GetMapping("/fluxo-caixa")
    public ResponseEntity<?> fluxoCaixa(
            @AuthenticationPrincipal UsuarioAutenticado usuario,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim) {
        return ResponseEntity.ok(dashboardService.fluxoCaixa(usuario.getId(), inicio, fim));
    }
}
