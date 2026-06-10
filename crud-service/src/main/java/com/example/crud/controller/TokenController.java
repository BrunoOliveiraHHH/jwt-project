package com.example.crud.controller;

import com.example.crud.dto.TokenDtos.TokenResponse;
import com.example.crud.service.TokenService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/tokens")
@PreAuthorize("hasRole('ADMIN')")
public class TokenController {

    private final TokenService service;

    public TokenController(TokenService service) {
        this.service = service;
    }

    @GetMapping
    public List<TokenResponse> listar(@RequestParam(required = false) Long usuarioId) {
        return usuarioId == null ? service.listar() : service.listarPorUsuario(usuarioId);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> revogar(@PathVariable Long id) {
        service.revogar(id);
        return ResponseEntity.noContent().build();
    }
}
