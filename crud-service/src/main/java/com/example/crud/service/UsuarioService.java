package com.example.crud.service;

import com.example.crud.dto.UsuarioDtos.UsuarioCreateRequest;
import com.example.crud.dto.UsuarioDtos.UsuarioResponse;
import com.example.crud.dto.UsuarioDtos.UsuarioUpdateRequest;
import com.example.crud.entity.Perfil;
import com.example.crud.entity.Usuario;
import com.example.crud.exception.ConflictException;
import com.example.crud.exception.NotFoundException;
import com.example.crud.mapper.DtoMapper;
import com.example.crud.repository.PerfilRepository;
import com.example.crud.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepo;
    private final PerfilRepository perfilRepo;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepo, PerfilRepository perfilRepo,
                          PasswordEncoder passwordEncoder) {
        this.usuarioRepo = usuarioRepo;
        this.perfilRepo = perfilRepo;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponse> listar() {
        return usuarioRepo.findAll().stream().map(DtoMapper::toUsuario).toList();
    }

    @Transactional(readOnly = true)
    public UsuarioResponse buscar(Long id) {
        return DtoMapper.toUsuario(getOrThrow(id));
    }

    @Transactional
    public UsuarioResponse criar(UsuarioCreateRequest req) {
        if (usuarioRepo.existsByLogin(req.login())) {
            throw new ConflictException("Login ja existe: " + req.login());
        }
        Usuario u = new Usuario();
        u.setLogin(req.login());
        u.setSenha(passwordEncoder.encode(req.senha()));
        u.setNome(req.nome());
        u.setEmail(req.email());
        u.setAtivo(req.ativo() == null || req.ativo());
        u.setPerfis(resolverPerfis(req.perfilIds()));
        return DtoMapper.toUsuario(usuarioRepo.save(u));
    }

    @Transactional
    public UsuarioResponse atualizar(Long id, UsuarioUpdateRequest req) {
        Usuario u = getOrThrow(id);
        u.setNome(req.nome());
        u.setEmail(req.email());
        if (req.ativo() != null) {
            u.setAtivo(req.ativo());
        }
        if (req.senha() != null && !req.senha().isBlank()) {
            u.setSenha(passwordEncoder.encode(req.senha()));
        }
        if (req.perfilIds() != null) {
            u.setPerfis(resolverPerfis(req.perfilIds()));
        }
        return DtoMapper.toUsuario(usuarioRepo.save(u));
    }

    @Transactional
    public void remover(Long id) {
        Usuario u = getOrThrow(id);
        usuarioRepo.delete(u);
    }

    private Set<Perfil> resolverPerfis(Set<Long> ids) {
        Set<Perfil> perfis = new HashSet<>();
        if (ids == null) {
            return perfis;
        }
        for (Long pid : ids) {
            perfis.add(perfilRepo.findById(pid)
                    .orElseThrow(() -> new NotFoundException("Perfil nao encontrado: " + pid)));
        }
        return perfis;
    }

    private Usuario getOrThrow(Long id) {
        return usuarioRepo.findById(id)
                .orElseThrow(() -> new NotFoundException("Usuario nao encontrado: " + id));
    }
}
