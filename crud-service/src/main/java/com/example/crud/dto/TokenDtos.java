package com.example.crud.dto;

import java.time.LocalDateTime;

/**
 * Agrupador dos DTOs (records) usados na saida de dados de tokens pelos
 * endpoints {@code /tokens}.
 */
public class TokenDtos {

    /**
     * DTO de saida que representa um token retornado pela API.
     *
     * <p>Por seguranca, nao expoe o hash do token.</p>
     *
     * @param id        identificador do token
     * @param usuarioId identificador do usuario dono do token
     * @param tipo      tipo do token (ex.: {@code REFRESH})
     * @param expiraEm  data/hora de expiracao
     * @param revogado  indica se o token foi revogado
     * @param criadoEm  data/hora de criacao
     */
    public record TokenResponse(
            Long id,
            Long usuarioId,
            String tipo,
            LocalDateTime expiraEm,
            boolean revogado,
            LocalDateTime criadoEm
    ) {}
}
