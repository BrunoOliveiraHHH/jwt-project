package com.example.auth.entity;

import jakarta.persistence.*;

/**
 * Mapeamento (somente leitura para login) da tabela {@code perfil},
 * cujo schema e mantido pelo crud-service.
 *
 * <p>Representa um perfil/papel (role) atribuivel a um usuario. O nome do
 * perfil (ex.: {@code ADMIN}, {@code USER}) e usado para compor a claim
 * {@code roles} do access token JWT, recebendo o prefixo {@code ROLE_} no
 * momento da emissao.</p>
 */
@Entity
@Table(name = "perfil")
public class Perfil {

    /** Identificador unico do perfil (chave primaria da tabela {@code perfil}). */
    @Id
    private Long id;

    /** Nome do perfil/papel (ex.: {@code ADMIN}, {@code USER}); base da claim {@code roles}. */
    @Column(nullable = false, unique = true, length = 50)
    private String nome;

    /**
     * Retorna o identificador do perfil.
     *
     * @return o id do perfil
     */
    public Long getId() { return id; }

    /**
     * Define o identificador do perfil.
     *
     * @param id o id a atribuir
     */
    public void setId(Long id) { this.id = id; }

    /**
     * Retorna o nome do perfil/papel.
     *
     * @return o nome do perfil (sem o prefixo {@code ROLE_})
     */
    public String getNome() { return nome; }

    /**
     * Define o nome do perfil/papel.
     *
     * @param nome o nome a atribuir
     */
    public void setNome(String nome) { this.nome = nome; }
}
