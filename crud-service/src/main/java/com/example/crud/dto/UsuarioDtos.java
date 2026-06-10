package com.example.crud.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;
import java.util.Set;

/**
 * Agrupador dos DTOs (records) usados na entrada e saida de dados de usuarios
 * pelos endpoints {@code /usuarios}.
 */
public class UsuarioDtos {

    /**
     * DTO de entrada para criacao de um novo usuario.
     *
     * @param login     login do usuario; obrigatorio, ate 100 caracteres
     * @param senha     senha em texto puro (sera codificada em BCrypt); obrigatoria, de 4 a 100 caracteres
     * @param nome      nome completo; obrigatorio, ate 150 caracteres
     * @param email     e-mail valido opcional; ate 150 caracteres
     * @param ativo     estado de ativacao; se {@code null}, assume ativo
     * @param perfilIds identificadores dos perfis a associar; pode ser {@code null}
     */
    public record UsuarioCreateRequest(
            @NotBlank @Size(max = 100) String login,
            @NotBlank @Size(min = 4, max = 100) String senha,
            @NotBlank @Size(max = 150) String nome,
            @Email @Size(max = 150) String email,
            Boolean ativo,
            Set<Long> perfilIds
    ) {}

    /**
     * DTO de entrada para atualizacao de um usuario existente.
     *
     * @param nome      nome completo; obrigatorio, ate 150 caracteres
     * @param email     e-mail valido opcional; ate 150 caracteres
     * @param ativo     novo estado de ativacao; se {@code null}, mantem o valor atual
     * @param senha     nova senha opcional; se preenchida (e nao em branco), troca a senha
     * @param perfilIds identificadores dos perfis; se {@code null}, mantem os perfis atuais
     */
    public record UsuarioUpdateRequest(
            @NotBlank @Size(max = 150) String nome,
            @Email @Size(max = 150) String email,
            Boolean ativo,
            // senha opcional: se preenchida, troca a senha
            @Size(min = 4, max = 100) String senha,
            Set<Long> perfilIds
    ) {}

    /**
     * DTO de saida que representa um usuario retornado pela API.
     *
     * <p>Nao expoe a senha. Inclui os perfis associados ja convertidos para
     * {@link PerfilDtos.PerfilResponse}.</p>
     *
     * @param id       identificador do usuario
     * @param login    login do usuario
     * @param nome     nome completo
     * @param email    e-mail do usuario
     * @param ativo    estado de ativacao
     * @param criadoEm data/hora de criacao
     * @param perfis   conjunto de perfis associados ao usuario
     */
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
