package com.example.crud.dto;

import java.time.LocalDateTime;

public class TokenDtos {

    public record TokenResponse(
            Long id,
            Long usuarioId,
            String tipo,
            LocalDateTime expiraEm,
            boolean revogado,
            LocalDateTime criadoEm
    ) {}
}
