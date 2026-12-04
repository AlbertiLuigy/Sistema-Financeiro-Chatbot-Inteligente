package com.chatbot.financeiro.user;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.chatbot.financeiro.security.UsuarioAutenticado;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/users")
public class UserController {
    
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    /** Cadastro público de usuário (PF ou PJ). */
    @PostMapping
    public ResponseEntity<?> cadastrar(@RequestBody UserCreateRequest request) {
        UserResponse salvo = userService.cadastrar(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(salvo);
    }

    /** Retorna os dados do usuário autenticado. */
    @GetMapping("/me")
    public ResponseEntity<?> meuPerfil(@AuthenticationPrincipal UsuarioAutenticado usuario) {
        return ResponseEntity.ok(userService.buscarPorId(usuario.getId()));
    }

    /** Atualiza os dados do próprio usuário autenticado. */
    @PutMapping("/me")
    public ResponseEntity<UserResponse> atualizarMeuPerfil(
            @AuthenticationPrincipal UsuarioAutenticado usuario,
            @Valid @RequestBody UserUpdateRequest request) {
        return ResponseEntity.ok(userService.atualizar(usuario.getId(), request));
    }

    /** Desativa (exclusão lógica) o próprio usuário autenticado. */
    @DeleteMapping("/me")
    public ResponseEntity<?> desativarMeuPerfil(@AuthenticationPrincipal UsuarioAutenticado usuario) {
        userService.desativar(usuario.getId());
        return ResponseEntity.noContent().build();
    }
}
