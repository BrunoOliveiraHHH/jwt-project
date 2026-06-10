package com.example.crud.controller;

import com.example.crud.dto.UsuarioDtos.UsuarioCreateRequest;
import com.example.crud.dto.UsuarioDtos.UsuarioResponse;
import com.example.crud.dto.UsuarioDtos.UsuarioUpdateRequest;
import com.example.crud.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controlador REST que expoe as operacoes de CRUD de usuarios no caminho {@code /usuarios}.
 *
 * <p>As operacoes de leitura exigem apenas autenticacao (JWT valido); as operacoes de
 * escrita (criar, atualizar, remover) exigem o papel ADMIN via
 * {@code @PreAuthorize("hasRole('ADMIN')")}.</p>
 */
@RestController
@RequestMapping("/usuarios")
public class UsuarioController {

    /** Servico de aplicacao que implementa as regras de negocio de usuarios. */
    private final UsuarioService service;

    /**
     * Cria o controlador com o servico de usuarios injetado.
     *
     * @param service o servico de usuarios
     */
    public UsuarioController(UsuarioService service) {
        this.service = service;
    }

    /**
     * Lista todos os usuarios.
     *
     * @return a lista de usuarios
     */
    @GetMapping
    public List<UsuarioResponse> listar() {
        return service.listar();
    }

    /**
     * Busca um usuario pelo seu identificador.
     *
     * @param id o identificador do usuario
     * @return o usuario correspondente
     */
    @GetMapping("/{id}")
    public UsuarioResponse buscar(@PathVariable Long id) {
        return service.buscar(id);
    }

    /**
     * Cria um novo usuario. Requer o papel ADMIN.
     *
     * @param req os dados do usuario a criar
     * @return resposta HTTP 201 (Created) com o usuario criado
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UsuarioResponse> criar(@Valid @RequestBody UsuarioCreateRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.criar(req));
    }

    /**
     * Atualiza um usuario existente. Requer o papel ADMIN.
     *
     * @param id  o identificador do usuario a atualizar
     * @param req os novos dados do usuario
     * @return o usuario atualizado
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public UsuarioResponse atualizar(@PathVariable Long id, @Valid @RequestBody UsuarioUpdateRequest req) {
        return service.atualizar(id, req);
    }

    /**
     * Remove um usuario existente. Requer o papel ADMIN.
     *
     * @param id o identificador do usuario a remover
     * @return resposta HTTP 204 (No Content)
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> remover(@PathVariable Long id) {
        service.remover(id);
        return ResponseEntity.noContent().build();
    }
}
