package com.example.auth.controller;

import com.example.auth.dto.AuthDtos.LoginRequest;
import com.example.auth.dto.AuthDtos.RefreshRequest;
import com.example.auth.dto.AuthDtos.TokenResponse;
import com.example.auth.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controller REST que expoe os endpoints publicos de autenticacao sob {@code /auth}.
 *
 * <p>Recebe as requisicoes HTTP de login, renovacao (refresh) e logout, valida o
 * corpo recebido e delega a logica ao {@link AuthService}, retornando os tokens
 * emitidos ou o status apropriado.</p>
 */
@RestController
@RequestMapping("/auth")
public class AuthController {

    /** Servico de autenticacao que concentra a logica de login, refresh e logout. */
    private final AuthService authService;

    /**
     * Cria o controller injetando o servico de autenticacao.
     *
     * @param authService o servico que processa as operacoes de autenticacao
     */
    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /**
     * Autentica o usuario com login e senha e retorna o par de tokens emitidos.
     *
     * @param req o corpo da requisicao com as credenciais (validado)
     * @return a resposta com access token, refresh token e dados do usuario
     */
    @PostMapping("/login")
    public TokenResponse login(@Valid @RequestBody LoginRequest req) {
        return authService.login(req);
    }

    /**
     * Renova o par de tokens a partir de um refresh token valido (com rotacao).
     *
     * @param req o corpo da requisicao contendo o refresh token (validado)
     * @return a resposta com o novo par de tokens
     */
    @PostMapping("/refresh")
    public TokenResponse refresh(@Valid @RequestBody RefreshRequest req) {
        return authService.refresh(req.refreshToken());
    }

    /**
     * Efetua o logout revogando o refresh token informado.
     *
     * @param req o corpo da requisicao contendo o refresh token (validado)
     * @return resposta {@code 204 No Content} indicando sucesso
     */
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@Valid @RequestBody RefreshRequest req) {
        authService.logout(req.refreshToken());
        return ResponseEntity.noContent().build();
    }
}
