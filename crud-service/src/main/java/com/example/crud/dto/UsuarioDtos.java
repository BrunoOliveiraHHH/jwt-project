package com.example.crud.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;
import java.util.Set;

public class UsuarioDtos {

    public record UsuarioCreateRequest(
            @NotBlank @Size(max = 100) String login,
            @NotBlank @Size(min = 4, max = 100) String senha,
            @NotBlank @Size(max = 150) String nome,
            @Email @Size(max = 150) String email,
            Boolean ativo,
            Set<Long> perfilIds
    ) {}

    public record UsuarioUpdateRequest(
            @NotBlank @Size(max = 150) String nome,
            @Email @Size(max = 150) String email,
            Boolean ativo,
            // senha opcional: se preenchida, troca a senha
            @Size(min = 4, max = 100) String senha,
            Set<Long> perfilIds
    ) {}

    public record UsuarioResponse(
            Long id,
            String login,
            String nome,
            String email,
            boolean ativo,
            LocalDateTime criadoEm,
            Set<PerfilDtos.PerfilResponse> perfis
    ) {}
}
