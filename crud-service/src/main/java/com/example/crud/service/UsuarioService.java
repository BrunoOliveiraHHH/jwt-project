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

/**
 * Servico de aplicacao responsavel pelas regras de negocio de {@link Usuario}.
 *
 * <p>Orquestra as operacoes de CRUD sobre usuarios usadas pelo {@code UsuarioController},
 * incluindo a codificacao de senhas em BCrypt e a resolucao dos perfis associados.</p>
 */
@Service
public class UsuarioService {

    /** Repositorio de acesso a dados de usuarios. */
    private final UsuarioRepository usuarioRepo;
    /** Repositorio de acesso a dados de perfis, usado para resolver os perfis do usuario. */
    private final PerfilRepository perfilRepo;
    /** Codificador de senhas (BCrypt) aplicado antes de persistir a senha. */
    private final PasswordEncoder passwordEncoder;

    /**
     * Cria o servico com as dependencias injetadas.
     *
     * @param usuarioRepo     o repositorio de usuarios
     * @param perfilRepo      o repositorio de perfis
     * @param passwordEncoder o codificador de senhas BCrypt
     */
    public UsuarioService(UsuarioRepository usuarioRepo, PerfilRepository perfilRepo,
                          PasswordEncoder passwordEncoder) {
        this.usuarioRepo = usuarioRepo;
        this.perfilRepo = perfilRepo;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Lista todos os usuarios cadastrados.
     *
     * @return a lista de usuarios como DTOs de resposta
     */
    @Transactional(readOnly = true)
    public List<UsuarioResponse> listar() {
        return usuarioRepo.findAll().stream().map(DtoMapper::toUsuario).toList();
    }

    /**
     * Busca um usuario pelo seu identificador.
     *
     * @param id o identificador do usuario
     * @return o usuario correspondente como DTO de resposta
     * @throws NotFoundException se nao existir usuario com o id informado
     */
    @Transactional(readOnly = true)
    public UsuarioResponse buscar(Long id) {
        return DtoMapper.toUsuario(getOrThrow(id));
    }

    /**
     * Cria um novo usuario, codificando a senha em BCrypt e associando os perfis informados.
     *
     * @param req os dados do usuario a criar
     * @return o usuario criado como DTO de resposta
     * @throws ConflictException se ja existir um usuario com o mesmo login
     * @throws NotFoundException se algum perfil informado nao existir
     */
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

    /**
     * Atualiza um usuario existente. A senha so e alterada se informada e nao vazia;
     * os perfis so sao alterados se a lista de ids for informada.
     *
     * @param id  o identificador do usuario a atualizar
     * @param req os novos dados do usuario
     * @return o usuario atualizado como DTO de resposta
     * @throws NotFoundException se nao existir usuario com o id informado, ou se algum perfil informado nao existir
     */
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

    /**
     * Remove um usuario existente.
     *
     * @param id o identificador do usuario a remover
     * @throws NotFoundException se nao existir usuario com o id informado
     */
    @Transactional
    public void remover(Long id) {
        Usuario u = getOrThrow(id);
        usuarioRepo.delete(u);
    }

    /**
     * Resolve um conjunto de ids de perfis nas respectivas entidades {@link Perfil}.
     *
     * @param ids os identificadores de perfis; se {@code null}, retorna conjunto vazio
     * @return o conjunto de perfis correspondentes
     * @throws NotFoundException se algum id de perfil nao existir
     */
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

    /**
     * Recupera um usuario pelo id ou lanca excecao caso nao exista.
     *
     * @param id o identificador do usuario
     * @return a entidade {@link Usuario} encontrada
     * @throws NotFoundException se nao existir usuario com o id informado
     */
    private Usuario getOrThrow(Long id) {
        return usuarioRepo.findById(id)
                .orElseThrow(() -> new NotFoundException("Usuario nao encontrado: " + id));
    }
}
