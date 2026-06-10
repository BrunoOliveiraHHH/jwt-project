package com.example.auth.dto;

import jakarta.validation.constraints.NotBlank;

import java.util.List;

/**
 * Agrupador dos objetos de transferencia de dados (DTOs) usados pelos endpoints
 * de autenticacao, expondo os contratos de requisicao e resposta da API.
 */
public class AuthDtos {

    /**
     * Corpo da requisicao de login com as credenciais do usuario.
     *
     * @param login o login do usuario (obrigatorio)
     * @param senha a senha em texto puro a ser validada (obrigatoria)
     */
    public record LoginRequest(
            @NotBlank String login,
            @NotBlank String senha
    ) {}

    /**
     * Corpo das requisicoes de refresh e logout, contendo o refresh token opaco.
     *
     * @param refreshToken o refresh token cru emitido anteriormente (obrigatorio)
     */
    public record RefreshRequest(
            @NotBlank String refreshToken
    ) {}

    /**
     * Resposta retornada apos login ou refresh bem-sucedidos, com os tokens emitidos.
     *
     * @param accessToken  o access token JWT assinado em RS256
     * @param refreshToken o novo refresh token opaco (valor cru)
     * @param tokenType    o tipo do token, sempre {@code Bearer}
     * @param expiresIn    o tempo de vida do access token em segundos
     * @param login        o login do usuario autenticado
     * @param roles        os perfis do usuario (sem o prefixo {@code ROLE_})
     */
    public record TokenResponse(
            String accessToken,
            String refreshToken,
            String tokenType,
            long expiresIn,
            String login,
            List<String> roles
    ) {}
}
