package com.chatbot.financeiro.categoria;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/categorias")
public class CategoriaController {

    private final CategoriaService categoriaService;

    public CategoriaController(CategoriaService categoriaService) {
        this.categoriaService = categoriaService;
    }

    @PostMapping
    public ResponseEntity<?> criar(@PathVariable Integer userId, @RequestBody CategoriaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(categoriaService.criar(userId, request));
    }

    @GetMapping
    public ResponseEntity<?> listarPorUsuario(
            @PathVariable Integer userId,
            @RequestParam(required = false) TipoCategoria tipo
    ) {
        return ResponseEntity.ok(categoriaService.listarPorUsuario(userId, tipo));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> buscarPorId(@PathVariable Integer userId, @PathVariable Integer id) {
        return ResponseEntity.ok(categoriaService.buscarPorId(userId, id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> atualizar(
            @PathVariable Integer userId,
            @PathVariable Integer id,
            @RequestBody CategoriaRequest request
    ) {
        return ResponseEntity.ok(categoriaService.atualizar(userId, id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> excluir(@PathVariable Integer userId, @PathVariable Integer id) {
        categoriaService.excluir(userId, id);
        return ResponseEntity.noContent().build();
    }
    
}
