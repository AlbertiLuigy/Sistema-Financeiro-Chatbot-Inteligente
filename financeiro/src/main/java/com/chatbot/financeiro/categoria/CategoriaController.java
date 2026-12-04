package com.chatbot.financeiro.categoria;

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
@RequestMapping("/api/categorias")
public class CategoriaController {

    private final CategoriaService categoriaService;

    public CategoriaController(CategoriaService categoriaService) {
        this.categoriaService = categoriaService;
    }

    @PostMapping
    public ResponseEntity<?> criar(
            @AuthenticationPrincipal UsuarioAutenticado usuario,
            @RequestBody CategoriaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(categoriaService.criar(usuario.getId(), request));
    }

    @GetMapping
    public ResponseEntity<?> listarPorUsuario(
            @AuthenticationPrincipal UsuarioAutenticado usuario,
            @RequestParam(required = false) TipoCategoria tipo
    ) {
        return ResponseEntity.ok(categoriaService.listarPorUsuario(usuario.getId(), tipo));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> buscarPorId(
            @AuthenticationPrincipal UsuarioAutenticado usuario,
            @PathVariable Integer id) {
        return ResponseEntity.ok(categoriaService.buscarPorId(usuario.getId(), id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> atualizar(
            @AuthenticationPrincipal UsuarioAutenticado usuario,
            @PathVariable Integer id,
            @RequestBody CategoriaRequest request
    ) {
        return ResponseEntity.ok(categoriaService.atualizar(usuario.getId(), id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> excluir(
            @AuthenticationPrincipal UsuarioAutenticado usuario,
            @PathVariable Integer id) {
        categoriaService.excluir(usuario.getId(), id);
        return ResponseEntity.noContent().build();
    }
}
