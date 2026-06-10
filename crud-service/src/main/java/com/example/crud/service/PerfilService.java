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

/**
 * Servico de aplicacao responsavel pelas regras de negocio de {@link Perfil}.
 *
 * <p>Orquestra as operacoes de CRUD sobre perfis usadas pelo {@code PerfilController},
 * delegando a persistencia ao {@link PerfilRepository} e convertendo entidades em DTOs.</p>
 */
@Service
public class PerfilService {

    /** Repositorio de acesso a dados de perfis. */
    private final PerfilRepository repo;

    /**
     * Cria o servico com o repositorio de perfis injetado.
     *
     * @param repo o repositorio de perfis
     */
    public PerfilService(PerfilRepository repo) {
        this.repo = repo;
    }

    /**
     * Lista todos os perfis cadastrados.
     *
     * @return a lista de perfis como DTOs de resposta
     */
    @Transactional(readOnly = true)
    public List<PerfilResponse> listar() {
        return repo.findAll().stream().map(DtoMapper::toPerfil).toList();
    }

    /**
     * Busca um perfil pelo seu identificador.
     *
     * @param id o identificador do perfil
     * @return o perfil correspondente como DTO de resposta
     * @throws NotFoundException se nao existir perfil com o id informado
     */
    @Transactional(readOnly = true)
    public PerfilResponse buscar(Long id) {
        return DtoMapper.toPerfil(getOrThrow(id));
    }

    /**
     * Cria um novo perfil.
     *
     * @param req os dados do perfil a criar
     * @return o perfil criado como DTO de resposta
     * @throws ConflictException se ja existir um perfil com o mesmo nome
     */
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

    /**
     * Atualiza os dados de um perfil existente.
     *
     * @param id  o identificador do perfil a atualizar
     * @param req os novos dados do perfil
     * @return o perfil atualizado como DTO de resposta
     * @throws NotFoundException se nao existir perfil com o id informado
     */
    @Transactional
    public PerfilResponse atualizar(Long id, PerfilRequest req) {
        Perfil p = getOrThrow(id);
        p.setNome(req.nome());
        p.setDescricao(req.descricao());
        return DtoMapper.toPerfil(repo.save(p));
    }

    /**
     * Remove um perfil existente.
     *
     * @param id o identificador do perfil a remover
     * @throws NotFoundException se nao existir perfil com o id informado
     */
    @Transactional
    public void remover(Long id) {
        Perfil p = getOrThrow(id);
        repo.delete(p);
    }

    /**
     * Recupera um perfil pelo id ou lanca excecao caso nao exista.
     *
     * @param id o identificador do perfil
     * @return a entidade {@link Perfil} encontrada
     * @throws NotFoundException se nao existir perfil com o id informado
     */
    private Perfil getOrThrow(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new NotFoundException("Perfil nao encontrado: " + id));
    }
}
