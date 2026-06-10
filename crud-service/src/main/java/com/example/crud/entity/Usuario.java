package com.example.crud.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/**
 * Entidade JPA que representa um usuario do sistema.
 *
 * <p>Mapeada para a tabela {@code usuario}, cujo schema e mantido pelas migrations
 * Flyway deste servico. A senha e sempre persistida com hash BCrypt. O usuario possui
 * um conjunto de {@link Perfil perfis} (relacionamento muitos-para-muitos via tabela
 * de juncao {@code usuario_perfil}) que define seus papeis de acesso.</p>
 */
@Entity
@Table(name = "usuario")
public class Usuario {

    /** Identificador unico do usuario, gerado pelo banco (chave primaria). */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Login (nome de usuario) usado para autenticacao; obrigatorio e unico. */
    @Column(nullable = false, unique = true, length = 100)
    private String login;

    /** Senha armazenada com hash BCrypt; nunca em texto puro. */
    @Column(nullable = false, length = 100)
    private String senha;

    /** Nome completo do usuario; obrigatorio. */
    @Column(nullable = false, length = 150)
    private String nome;

    /** Endereco de e-mail opcional do usuario. */
    @Column(length = 150)
    private String email;

    /** Indica se o usuario esta ativo; padrao {@code true}. */
    @Column(nullable = false)
    private boolean ativo = true;

    /** Data/hora de criacao do registro; definida no momento da instanciacao. */
    @Column(name = "criado_em", nullable = false)
    private LocalDateTime criadoEm = LocalDateTime.now();

    /** Conjunto de perfis (papeis) associados ao usuario, carregado de forma EAGER. */
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "usuario_perfil",
            joinColumns = @JoinColumn(name = "usuario_id"),
            inverseJoinColumns = @JoinColumn(name = "perfil_id")
    )
    private Set<Perfil> perfis = new HashSet<>();

    /**
     * @return o identificador unico do usuario
     */
    public Long getId() { return id; }
    /**
     * @param id o identificador unico do usuario
     */
    public void setId(Long id) { this.id = id; }

    /**
     * @return o login do usuario
     */
    public String getLogin() { return login; }
    /**
     * @param login o login do usuario
     */
    public void setLogin(String login) { this.login = login; }

    /**
     * @return a senha (hash BCrypt) do usuario
     */
    public String getSenha() { return senha; }
    /**
     * @param senha a senha ja codificada em BCrypt a ser armazenada
     */
    public void setSenha(String senha) { this.senha = senha; }

    /**
     * @return o nome completo do usuario
     */
    public String getNome() { return nome; }
    /**
     * @param nome o nome completo do usuario
     */
    public void setNome(String nome) { this.nome = nome; }

    /**
     * @return o e-mail do usuario
     */
    public String getEmail() { return email; }
    /**
     * @param email o e-mail do usuario
     */
    public void setEmail(String email) { this.email = email; }

    /**
     * @return {@code true} se o usuario estiver ativo
     */
    public boolean isAtivo() { return ativo; }
    /**
     * @param ativo o estado de ativacao do usuario
     */
    public void setAtivo(boolean ativo) { this.ativo = ativo; }

    /**
     * @return a data/hora de criacao do usuario
     */
    public LocalDateTime getCriadoEm() { return criadoEm; }
    /**
     * @param criadoEm a data/hora de criacao do usuario
     */
    public void setCriadoEm(LocalDateTime criadoEm) { this.criadoEm = criadoEm; }

    /**
     * @return o conjunto de perfis associados ao usuario
     */
    public Set<Perfil> getPerfis() { return perfis; }
    /**
     * @param perfis o conjunto de perfis a associar ao usuario
     */
    public void setPerfis(Set<Perfil> perfis) { this.perfis = perfis; }
}
