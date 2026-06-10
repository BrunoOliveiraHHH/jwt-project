package com.example.auth.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * Entidade que persiste os refresh tokens opacos emitidos pelo servico.
 *
 * <p>Por seguranca, o valor cru do refresh token nunca e armazenado: apenas o
 * seu hash SHA-256 (campo {@code token_hash}) e gravado na tabela {@code token}.
 * Cada registro controla a validade (expiracao) e a revogacao, permitindo a
 * rotacao de refresh tokens e o logout.</p>
 */
@Entity
@Table(name = "token")
public class Token {

    /** Identificador unico do token (chave primaria autoincremental). */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Id do usuario dono do token; usado para reemitir tokens no refresh. */
    @Column(name = "usuario_id", nullable = false)
    private Long usuarioId;

    /** Tipo do token; atualmente sempre {@code REFRESH}. */
    @Column(nullable = false, length = 20)
    private String tipo = "REFRESH";

    /** Hash SHA-256 (Base64) do refresh token cru; o valor original nunca e persistido. */
    @Column(name = "token_hash", nullable = false, unique = true)
    private String tokenHash;

    /** Instante de expiracao do token; apos esta data o refresh e rejeitado. */
    @Column(name = "expira_em", nullable = false)
    private LocalDateTime expiraEm;

    /** Indica se o token foi revogado (por logout ou rotacao); se {@code true} o refresh e rejeitado. */
    @Column(nullable = false)
    private boolean revogado = false;

    /** Instante de criacao do token, preenchido na emissao. */
    @Column(name = "criado_em", nullable = false)
    private LocalDateTime criadoEm = LocalDateTime.now();

    /**
     * Retorna o identificador do token.
     *
     * @return o id do token
     */
    public Long getId() { return id; }

    /**
     * Define o identificador do token.
     *
     * @param id o id a atribuir
     */
    public void setId(Long id) { this.id = id; }

    /**
     * Retorna o id do usuario dono do token.
     *
     * @return o id do usuario associado
     */
    public Long getUsuarioId() { return usuarioId; }

    /**
     * Define o id do usuario dono do token.
     *
     * @param usuarioId o id do usuario a associar
     */
    public void setUsuarioId(Long usuarioId) { this.usuarioId = usuarioId; }

    /**
     * Retorna o tipo do token.
     *
     * @return o tipo (ex.: {@code REFRESH})
     */
    public String getTipo() { return tipo; }

    /**
     * Define o tipo do token.
     *
     * @param tipo o tipo a atribuir
     */
    public void setTipo(String tipo) { this.tipo = tipo; }

    /**
     * Retorna o hash SHA-256 do refresh token.
     *
     * @return o hash do token armazenado
     */
    public String getTokenHash() { return tokenHash; }

    /**
     * Define o hash SHA-256 do refresh token.
     *
     * @param tokenHash o hash a armazenar
     */
    public void setTokenHash(String tokenHash) { this.tokenHash = tokenHash; }

    /**
     * Retorna o instante de expiracao do token.
     *
     * @return a data/hora de expiracao
     */
    public LocalDateTime getExpiraEm() { return expiraEm; }

    /**
     * Define o instante de expiracao do token.
     *
     * @param expiraEm a data/hora de expiracao a atribuir
     */
    public void setExpiraEm(LocalDateTime expiraEm) { this.expiraEm = expiraEm; }

    /**
     * Indica se o token foi revogado.
     *
     * @return {@code true} se revogado; {@code false} caso contrario
     */
    public boolean isRevogado() { return revogado; }

    /**
     * Define o estado de revogacao do token.
     *
     * @param revogado {@code true} para revogar o token
     */
    public void setRevogado(boolean revogado) { this.revogado = revogado; }

    /**
     * Retorna o instante de criacao do token.
     *
     * @return a data/hora de criacao
     */
    public LocalDateTime getCriadoEm() { return criadoEm; }

    /**
     * Define o instante de criacao do token.
     *
     * @param criadoEm a data/hora de criacao a atribuir
     */
    public void setCriadoEm(LocalDateTime criadoEm) { this.criadoEm = criadoEm; }
}
