package com.example.auth.service;

import com.example.auth.entity.Token;
import com.example.auth.repository.TokenRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;

/**
 * Servico que gerencia o ciclo de vida dos refresh tokens opacos.
 *
 * <p>Diferentemente do access token (um JWT autocontido), o refresh token e um
 * valor aleatorio opaco. Por seguranca, apenas o seu hash SHA-256 e persistido
 * na tabela {@code token}; o valor cru e devolvido ao cliente uma unica vez. O
 * servico cobre a emissao, validacao (verificando revogacao e expiracao) e a
 * revogacao usada no logout e na rotacao de tokens. O TTL e de 1209600s.</p>
 */
@Service
public class RefreshTokenService {

    /** Repositorio de persistencia dos refresh tokens (por hash). */
    private final TokenRepository tokenRepo;

    /** Fonte de aleatoriedade criptografica usada para gerar os tokens opacos. */
    private final SecureRandom random = new SecureRandom();

    /** Tempo de vida do refresh token, em segundos (1209600s). */
    @Value("${jwt.refresh-token-ttl}")
    private long refreshTtlSeconds;

    /**
     * Cria o servico injetando o repositorio de tokens.
     *
     * @param tokenRepo o repositorio usado para persistir e consultar tokens
     */
    public RefreshTokenService(TokenRepository tokenRepo) {
        this.tokenRepo = tokenRepo;
    }

    /**
     * Cria um refresh token opaco, persiste apenas o hash e retorna o valor cru ao cliente.
     *
     * <p>Gera 48 bytes aleatorios, codifica em Base64 URL-safe, persiste o hash
     * SHA-256 com a expiracao calculada a partir do TTL configurado e retorna o
     * valor cru, que nao podera ser recuperado posteriormente.</p>
     *
     * @param usuarioId o id do usuario dono do token
     * @return o valor cru do refresh token (a ser entregue ao cliente)
     */
    @Transactional
    public String emitir(Long usuarioId) {
        byte[] bytes = new byte[48];
        random.nextBytes(bytes);
        String raw = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);

        Token token = new Token();
        token.setUsuarioId(usuarioId);
        token.setTipo("REFRESH");
        token.setTokenHash(hash(raw));
        token.setExpiraEm(LocalDateTime.now().plusSeconds(refreshTtlSeconds));
        token.setRevogado(false);
        tokenRepo.save(token);
        return raw;
    }

    /**
     * Valida o refresh token cru; lanca excecao se invalido/expirado/revogado.
     *
     * <p>Calcula o hash do valor recebido, localiza o token correspondente e
     * verifica se ele nao foi revogado nem expirou.</p>
     *
     * @param rawToken o valor cru do refresh token apresentado pelo cliente
     * @return o {@link Token} valido correspondente
     * @throws IllegalArgumentException se o token nao existir, estiver revogado ou expirado
     */
    @Transactional(readOnly = true)
    public Token validar(String rawToken) {
        Token token = tokenRepo.findByTokenHash(hash(rawToken))
                .orElseThrow(() -> new IllegalArgumentException("Refresh token invalido"));
        if (token.isRevogado()) {
            throw new IllegalArgumentException("Refresh token revogado");
        }
        if (token.getExpiraEm().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Refresh token expirado");
        }
        return token;
    }

    /**
     * Revoga o refresh token correspondente ao valor cru informado, marcando-o
     * como revogado. Caso o token nao seja encontrado, a operacao e silenciosa.
     * Usado no logout e na rotacao de tokens durante o refresh.
     *
     * @param rawToken o valor cru do refresh token a revogar
     */
    @Transactional
    public void revogar(String rawToken) {
        tokenRepo.findByTokenHash(hash(rawToken)).ifPresent(t -> {
            t.setRevogado(true);
            tokenRepo.save(t);
        });
    }

    /**
     * Calcula o hash SHA-256 (codificado em Base64) de um valor de token, usado
     * tanto na persistencia quanto na busca, de modo que o valor cru nunca seja
     * armazenado.
     *
     * @param value o valor cru a ser resumido
     * @return o hash SHA-256 em Base64
     * @throws IllegalStateException se o algoritmo SHA-256 nao estiver disponivel
     */
    private String hash(String value) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(value.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(digest);
        } catch (Exception e) {
            throw new IllegalStateException("Falha ao calcular hash do token", e);
        }
    }
}
