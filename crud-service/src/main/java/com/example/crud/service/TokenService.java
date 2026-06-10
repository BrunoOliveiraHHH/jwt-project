package com.example.crud.service;

import com.example.crud.dto.TokenDtos.TokenResponse;
import com.example.crud.exception.NotFoundException;
import com.example.crud.mapper.DtoMapper;
import com.example.crud.repository.TokenRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TokenService {

    private final TokenRepository repo;

    public TokenService(TokenRepository repo) {
        this.repo = repo;
    }

    @Transactional(readOnly = true)
    public List<TokenResponse> listar() {
        return repo.findAll().stream().map(DtoMapper::toToken).toList();
    }

    @Transactional(readOnly = true)
    public List<TokenResponse> listarPorUsuario(Long usuarioId) {
        return repo.findByUsuarioId(usuarioId).stream().map(DtoMapper::toToken).toList();
    }

    @Transactional
    public void revogar(Long id) {
        var token = repo.findById(id)
                .orElseThrow(() -> new NotFoundException("Token nao encontrado: " + id));
        token.setRevogado(true);
        repo.save(token);
    }
}
