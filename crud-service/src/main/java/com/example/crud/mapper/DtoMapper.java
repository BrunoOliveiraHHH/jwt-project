package com.example.crud.mapper;

import com.example.crud.dto.PerfilDtos.PerfilResponse;
import com.example.crud.dto.TokenDtos.TokenResponse;
import com.example.crud.dto.UsuarioDtos.UsuarioResponse;
import com.example.crud.entity.Perfil;
import com.example.crud.entity.Token;
import com.example.crud.entity.Usuario;

import java.util.stream.Collectors;

/**
 * Utilitario estatico responsavel por converter as entidades JPA
 * ({@link Perfil}, {@link Usuario}, {@link Token}) em seus respectivos DTOs de
 * resposta expostos pela API.
 *
 * <p>Classe final e sem estado; nao deve ser instanciada.</p>
 */
public final class DtoMapper {

    /** Construtor privado para impedir instanciacao desta classe utilitaria. */
    private DtoMapper() {}

    /**
     * Converte uma entidade {@link Perfil} em seu DTO de resposta.
     *
     * @param p a entidade de perfil
     * @return o DTO {@link PerfilResponse} correspondente
     */
    public static PerfilResponse toPerfil(Perfil p) {
        return new PerfilResponse(p.getId(), p.getNome(), p.getDescricao());
    }

    /**
     * Converte uma entidade {@link Usuario} em seu DTO de resposta, incluindo
     * os perfis associados (sem expor a senha).
     *
     * @param u a entidade de usuario
     * @return o DTO {@link UsuarioResponse} correspondente
     */
    public static UsuarioResponse toUsuario(Usuario u) {
        return new UsuarioResponse(
                u.getId(),
                u.getLogin(),
                u.getNome(),
                u.getEmail(),
                u.isAtivo(),
                u.getCriadoEm(),
                u.getPerfis().stream().map(DtoMapper::toPerfil).collect(Collectors.toSet())
        );
    }

    /**
     * Converte uma entidade {@link Token} em seu DTO de resposta (sem expor o hash).
     *
     * @param t a entidade de token
     * @return o DTO {@link TokenResponse} correspondente
     */
    public static TokenResponse toToken(Token t) {
        return new TokenResponse(
                t.getId(),
                t.getUsuarioId(),
                t.getTipo(),
                t.getExpiraEm(),
                t.isRevogado(),
                t.getCriadoEm()
        );
    }
}
