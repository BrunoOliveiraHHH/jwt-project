package com.example.crud.controller;

import com.example.crud.dto.TokenDtos.TokenResponse;
import com.example.crud.service.TokenService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controlador REST que expoe as operacoes de tokens no caminho {@code /tokens}.
 *
 * <p>Todas as operacoes deste controlador (consulta e revogacao) exigem o papel ADMIN,
 * imposto em nivel de classe via {@code @PreAuthorize("hasRole('ADMIN')")}.</p>
 */
@RestController
@RequestMapping("/tokens")
@PreAuthorize("hasRole('ADMIN')")
public class TokenController {

    /** Servico de aplicacao que implementa as regras de negocio de tokens. */
    private final TokenService service;

    /**
     * Cria o controlador com o servico de tokens injetado.
     *
     * @param service o servico de tokens
     */
    public TokenController(TokenService service) {
        this.service = service;
    }

    /**
     * Lista tokens. Se {@code usuarioId} for informado, lista apenas os tokens
     * desse usuario; caso contrario, lista todos os tokens.
     *
     * @param usuarioId identificador do usuario para filtrar (opcional)
     * @return a lista de tokens correspondente
     */
    @GetMapping
    public List<TokenResponse> listar(@RequestParam(required = false) Long usuarioId) {
        return usuarioId == null ? service.listar() : service.listarPorUsuario(usuarioId);
    }

    /**
     * Revoga um token pelo seu identificador.
     *
     * @param id o identificador do token a revogar
     * @return resposta HTTP 204 (No Content)
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> revogar(@PathVariable Long id) {
        service.revogar(id);
        return ResponseEntity.noContent().build();
    }
}
