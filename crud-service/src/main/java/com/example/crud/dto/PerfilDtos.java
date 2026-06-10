package com.example.crud.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class PerfilDtos {

    public record PerfilRequest(
            @NotBlank @Size(max = 50) String nome,
            @Size(max = 255) String descricao
    ) {}

    public record PerfilResponse(
            Long id,
            String nome,
            String descricao
    ) {}
}
