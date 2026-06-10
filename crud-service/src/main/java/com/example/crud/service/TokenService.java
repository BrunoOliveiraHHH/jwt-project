package com.example.crud.service;

import com.example.crud.dto.TokenDtos.TokenResponse;
import com.example.crud.exception.NotFoundException;
import com.example.crud.mapper.DtoMapper;
import com.example.crud.repository.TokenRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Servico de aplicacao responsavel pelas regras de negocio de {@link Token}.
 *
 * <p>Orquestra a consulta e a revogacao de tokens usadas pelo {@code TokenController},
 * delegando a persistencia ao {@link TokenRepository}.</p>
 */
@Service
public class TokenService {

    /** Repositorio de acesso a dados de tokens. */
    private final TokenRepository repo;

    /**
     * Cria o servico com o repositorio de tokens injetado.
     *
     * @param repo o repositorio de tokens
     */
    public TokenService(TokenRepository repo) {
        this.repo = repo;
    }

    /**
     * Lista todos os tokens cadastrados.
     *
     * @return a lista de tokens como DTOs de resposta
     */
    @Transactional(readOnly = true)
    public List<TokenResponse> listar() {
        return repo.findAll().stream().map(DtoMapper::toToken).toList();
    }

    /**
     * Lista os tokens pertencentes a um usuario especifico.
     *
     * @param usuarioId o identificador do usuario
     * @return a lista de tokens do usuario como DTOs de resposta
     */
    @Transactional(readOnly = true)
    public List<TokenResponse> listarPorUsuario(Long usuarioId) {
        return repo.findByUsuarioId(usuarioId).stream().map(DtoMapper::toToken).toList();
    }

    /**
     * Revoga um token, marcando-o como revogado.
     *
     * @param id o identificador do token a revogar
     * @throws NotFoundException se nao existir token com o id informado
     */
    @Transactional
    public void revogar(Long id) {
        var token = repo.findById(id)
                .orElseThrow(() -> new NotFoundException("Token nao encontrado: " + id));
        token.setRevogado(true);
        repo.save(token);
    }
}
