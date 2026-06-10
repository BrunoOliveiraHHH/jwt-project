package com.example.crud.service;

import com.example.crud.dto.PerfilDtos.PerfilRequest;
import com.example.crud.dto.PerfilDtos.PerfilResponse;
import com.example.crud.entity.Perfil;
import com.example.crud.exception.ConflictException;
import com.example.crud.exception.NotFoundException;
import com.example.crud.mapper.DtoMapper;
import com.example.crud.repository.PerfilRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PerfilService {

    private final PerfilRepository repo;

    public PerfilService(PerfilRepository repo) {
        this.repo = repo;
    }

    @Transactional(readOnly = true)
    public List<PerfilResponse> listar() {
        return repo.findAll().stream().map(DtoMapper::toPerfil).toList();
    }

    @Transactional(readOnly = true)
    public PerfilResponse buscar(Long id) {
        return DtoMapper.toPerfil(getOrThrow(id));
    }

    @Transactional
    public PerfilResponse criar(PerfilRequest req) {
        if (repo.existsByNome(req.nome())) {
            throw new ConflictException("Perfil ja existe: " + req.nome());
        }
        Perfil p = new Perfil();
        p.setNome(req.nome());
        p.setDescricao(req.descricao());
        return DtoMapper.toPerfil(repo.save(p));
    }

    @Transactional
    public PerfilResponse atualizar(Long id, PerfilRequest req) {
        Perfil p = getOrThrow(id);
        p.setNome(req.nome());
        p.setDescricao(req.descricao());
        return DtoMapper.toPerfil(repo.save(p));
    }

    @Transactional
    public void remover(Long id) {
        Perfil p = getOrThrow(id);
        repo.delete(p);
    }

    private Perfil getOrThrow(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new NotFoundException("Perfil nao encontrado: " + id));
    }
}
