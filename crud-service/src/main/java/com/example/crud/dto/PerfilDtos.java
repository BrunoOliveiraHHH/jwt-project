package com.example.crud.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Agrupador dos DTOs (records) usados na entrada e saida de dados de perfis
 * pelos endpoints {@code /perfis}.
 */
public class PerfilDtos {

    /**
     * DTO de entrada para criacao/atualizacao de um perfil.
     *
     * @param nome      nome do perfil; obrigatorio, ate 50 caracteres
     * @param descricao descricao opcional do perfil; ate 255 caracteres
     */
    public record PerfilRequest(
            @NotBlank @Size(max = 50) String nome,
            @Size(max = 255) String descricao
    ) {}

    /**
     * DTO de saida que representa um perfil retornado pela API.
     *
     * @param id        identificador do perfil
     * @param nome      nome do perfil
     * @param descricao descricao do perfil
     */
    public record PerfilResponse(
            Long id,
            String nome,
            String descricao
    ) {}
}
