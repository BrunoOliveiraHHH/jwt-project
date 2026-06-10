package com.example.crud.entity;

import jakarta.persistence.*;

/**
 * Entidade JPA que representa um perfil (papel/role) atribuivel a usuarios.
 *
 * <p>Mapeada para a tabela {@code perfil}, cujo schema e mantido pelas migrations
 * Flyway deste servico. Perfis como {@code ADMIN} e {@code USER} sao usados para
 * controle de acesso; o relacionamento com {@link Usuario} e do tipo muitos-para-muitos.</p>
 */
@Entity
@Table(name = "perfil")
public class Perfil {

    /** Identificador unico do perfil, gerado pelo banco (chave primaria). */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Nome do perfil (ex.: {@code ADMIN}, {@code USER}); obrigatorio e unico. */
    @Column(nullable = false, unique = true, length = 50)
    private String nome;

    /** Descricao textual opcional do proposito do perfil. */
    @Column(length = 255)
    private String descricao;

    /**
     * @return o identificador unico do perfil
     */
    public Long getId() { return id; }
    /**
     * @param id o identificador unico do perfil
     */
    public void setId(Long id) { this.id = id; }

    /**
     * @return o nome do perfil
     */
    public String getNome() { return nome; }
    /**
     * @param nome o nome do perfil
     */
    public void setNome(String nome) { this.nome = nome; }

    /**
     * @return a descricao do perfil
     */
    public String getDescricao() { return descricao; }
    /**
     * @param descricao a descricao do perfil
     */
    public void setDescricao(String descricao) { this.descricao = descricao; }
}
