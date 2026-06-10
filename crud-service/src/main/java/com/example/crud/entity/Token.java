package com.example.crud.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * Entidade JPA que representa um token emitido para um usuario (tipicamente um
 * refresh token).
 *
 * <p>Mapeada para a tabela {@code token}, cujo schema e mantido pelas migrations
 * Flyway deste servico. Armazena apenas o hash do token (nunca o valor em texto puro),
 * controla sua expiracao e permite revogacao. E referenciado por usuario atraves
 * de {@code usuarioId}.</p>
 */
@Entity
@Table(name = "token")
public class Token {

    /** Identificador unico do token, gerado pelo banco (chave primaria). */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Identificador do usuario ao qual o token pertence. */
    @Column(name = "usuario_id", nullable = false)
    private Long usuarioId;

    /** Tipo do token (ex.: {@code REFRESH}); padrao {@code REFRESH}. */
    @Column(nullable = false, length = 20)
    private String tipo = "REFRESH";

    /** Hash do valor do token; obrigatorio e unico (o valor original nao e persistido). */
    @Column(name = "token_hash", nullable = false, unique = true)
    private String tokenHash;

    /** Data/hora de expiracao do token. */
    @Column(name = "expira_em", nullable = false)
    private LocalDateTime expiraEm;

    /** Indica se o token foi revogado; padrao {@code false}. */
    @Column(nullable = false)
    private boolean revogado = false;

    /** Data/hora de criacao do token; definida no momento da instanciacao. */
    @Column(name = "criado_em", nullable = false)
    private LocalDateTime criadoEm = LocalDateTime.now();

    /**
     * @return o identificador unico do token
     */
    public Long getId() { return id; }
    /**
     * @param id o identificador unico do token
     */
    public void setId(Long id) { this.id = id; }

    /**
     * @return o identificador do usuario dono do token
     */
    public Long getUsuarioId() { return usuarioId; }
    /**
     * @param usuarioId o identificador do usuario dono do token
     */
    public void setUsuarioId(Long usuarioId) { this.usuarioId = usuarioId; }

    /**
     * @return o tipo do token
     */
    public String getTipo() { return tipo; }
    /**
     * @param tipo o tipo do token
     */
    public void setTipo(String tipo) { this.tipo = tipo; }

    /**
     * @return o hash do token
     */
    public String getTokenHash() { return tokenHash; }
    /**
     * @param tokenHash o hash do token a armazenar
     */
    public void setTokenHash(String tokenHash) { this.tokenHash = tokenHash; }

    /**
     * @return a data/hora de expiracao do token
     */
    public LocalDateTime getExpiraEm() { return expiraEm; }
    /**
     * @param expiraEm a data/hora de expiracao do token
     */
    public void setExpiraEm(LocalDateTime expiraEm) { this.expiraEm = expiraEm; }

    /**
     * @return {@code true} se o token estiver revogado
     */
    public boolean isRevogado() { return revogado; }
    /**
     * @param revogado o estado de revogacao do token
     */
    public void setRevogado(boolean revogado) { this.revogado = revogado; }

    /**
     * @return a data/hora de criacao do token
     */
    public LocalDateTime getCriadoEm() { return criadoEm; }
    /**
     * @param criadoEm a data/hora de criacao do token
     */
    public void setCriadoEm(LocalDateTime criadoEm) { this.criadoEm = criadoEm; }
}
