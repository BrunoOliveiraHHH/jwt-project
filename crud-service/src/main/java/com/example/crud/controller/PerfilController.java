package com.example.crud.controller;

import com.example.crud.dto.PerfilDtos.PerfilRequest;
import com.example.crud.dto.PerfilDtos.PerfilResponse;
import com.example.crud.service.PerfilService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controlador REST que expoe as operacoes de CRUD de perfis no caminho {@code /perfis}.
 *
 * <p>As operacoes de leitura exigem apenas autenticacao (JWT valido); as operacoes de
 * escrita (criar, atualizar, remover) exigem o papel ADMIN via
 * {@code @PreAuthorize("hasRole('ADMIN')")}.</p>
 */
@RestController
@RequestMapping("/perfis")
public class PerfilController {

    /** Servico de aplicacao que implementa as regras de negocio de perfis. */
    private final PerfilService service;

    /**
     * Cria o controlador com o servico de perfis injetado.
     *
     * @param service o servico de perfis
     */
    public PerfilController(PerfilService service) {
        this.service = service;
    }

    /**
     * Lista todos os perfis.
     *
     * @return a lista de perfis
     */
    @GetMapping
    public List<PerfilResponse> listar() {
        return service.listar();
    }

    /**
     * Busca um perfil pelo seu identificador.
     *
     * @param id o identificador do perfil
     * @return o perfil correspondente
     */
    @GetMapping("/{id}")
    public PerfilResponse buscar(@PathVariable Long id) {
        return service.buscar(id);
    }

    /**
     * Cria um novo perfil. Requer o papel ADMIN.
     *
     * @param req os dados do perfil a criar
     * @return resposta HTTP 201 (Created) com o perfil criado
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PerfilResponse> criar(@Valid @RequestBody PerfilRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.criar(req));
    }

    /**
     * Atualiza um perfil existente. Requer o papel ADMIN.
     *
     * @param id  o identificador do perfil a atualizar
     * @param req os novos dados do perfil
     * @return o perfil atualizado
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public PerfilResponse atualizar(@PathVariable Long id, @Valid @RequestBody PerfilRequest req) {
        return service.atualizar(id, req);
    }

    /**
     * Remove um perfil existente. Requer o papel ADMIN.
     *
     * @param id o identificador do perfil a remover
     * @return resposta HTTP 204 (No Content)
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> remover(@PathVariable Long id) {
        service.remover(id);
        return ResponseEntity.noContent().build();
    }
}
