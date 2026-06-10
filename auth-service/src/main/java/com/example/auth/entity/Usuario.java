package com.example.auth.entity;

import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Set;

/**
 * Mapeamento (somente leitura para login) da tabela usuario,
 * cujo schema e mantido pelo crud-service.
 *
 * <p>Representa o usuario autenticavel do sistema. Durante o login, esta
 * entidade fornece a senha (hash BCrypt) para validacao das credenciais e os
 * perfis associados, que sao convertidos nas roles emitidas no access token
 * JWT. O carregamento dos perfis e EAGER para que estejam disponiveis na
 * montagem das claims.</p>
 */
@Entity
@Table(name = "usuario")
public class Usuario {

    /** Identificador unico do usuario (chave primaria); emitido na claim {@code uid} do JWT. */
    @Id
    private Long id;

    /** Login unico usado na autenticacao; emitido como {@code subject} do JWT. */
    @Column(nullable = false, unique = true, length = 100)
    private String login;

    /** Hash BCrypt da senha; comparado com a senha informada no login (nunca exposto em tokens). */
    @Column(nullable = false, length = 100)
    private String senha;

    /** Nome de exibicao do usuario; emitido na claim {@code nome} do JWT. */
    @Column(nullable = false, length = 150)
    private String nome;

    /** Indica se o usuario esta ativo; usuarios inativos tem o login negado. */
    @Column(nullable = false)
    private boolean ativo;

    /** Perfis (papeis) do usuario; convertidos em roles {@code ROLE_*} na claim {@code roles}. */
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "usuario_perfil",
            joinColumns = @JoinColumn(name = "usuario_id"),
            inverseJoinColumns = @JoinColumn(name = "perfil_id")
    )
    private Set<Perfil> perfis = new HashSet<>();

    /**
     * Retorna o identificador do usuario.
     *
     * @return o id do usuario
     */
    public Long getId() { return id; }

    /**
     * Define o identificador do usuario.
     *
     * @param id o id a atribuir
     */
    public void setId(Long id) { this.id = id; }

    /**
     * Retorna o login do usuario.
     *
     * @return o login usado na autenticacao
     */
    public String getLogin() { return login; }

    /**
     * Define o login do usuario.
     *
     * @param login o login a atribuir
     */
    public void setLogin(String login) { this.login = login; }

    /**
     * Retorna o hash da senha do usuario.
     *
     * @return o hash BCrypt da senha
     */
    public String getSenha() { return senha; }

    /**
     * Define o hash da senha do usuario.
     *
     * @param senha o hash da senha a atribuir
     */
    public void setSenha(String senha) { this.senha = senha; }

    /**
     * Retorna o nome de exibicao do usuario.
     *
     * @return o nome do usuario
     */
    public String getNome() { return nome; }

    /**
     * Define o nome de exibicao do usuario.
     *
     * @param nome o nome a atribuir
     */
    public void setNome(String nome) { this.nome = nome; }

    /**
     * Indica se o usuario esta ativo.
     *
     * @return {@code true} se o usuario pode autenticar; {@code false} caso contrario
     */
    public boolean isAtivo() { return ativo; }

    /**
     * Define o estado de ativacao do usuario.
     *
     * @param ativo {@code true} para ativo, {@code false} para inativo
     */
    public void setAtivo(boolean ativo) { this.ativo = ativo; }

    /**
     * Retorna os perfis (papeis) do usuario.
     *
     * @return o conjunto de perfis associados
     */
    public Set<Perfil> getPerfis() { return perfis; }

    /**
     * Define os perfis (papeis) do usuario.
     *
     * @param perfis o conjunto de perfis a atribuir
     */
    public void setPerfis(Set<Perfil> perfis) { this.perfis = perfis; }
}
