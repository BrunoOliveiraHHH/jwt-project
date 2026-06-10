package com.example.crud.mapper;

import com.example.crud.dto.PerfilDtos.PerfilResponse;
import com.example.crud.dto.TokenDtos.TokenResponse;
import com.example.crud.dto.UsuarioDtos.UsuarioResponse;
import com.example.crud.entity.Perfil;
import com.example.crud.entity.Token;
import com.example.crud.entity.Usuario;

import java.util.stream.Collectors;

public final class DtoMapper {

    private DtoMapper() {}

    public static PerfilResponse toPerfil(Perfil p) {
        return new PerfilResponse(p.getId(), p.getNome(), p.getDescricao());
    }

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
