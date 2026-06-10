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

@Service
public class RefreshTokenService {

    private final TokenRepository tokenRepo;
    private final SecureRandom random = new SecureRandom();

    @Value("${jwt.refresh-token-ttl}")
    private long refreshTtlSeconds;

    public RefreshTokenService(TokenRepository tokenRepo) {
        this.tokenRepo = tokenRepo;
    }

    /** Cria um refresh token opaco, persiste apenas o hash e retorna o valor cru ao cliente. */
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

    /** Valida o refresh token cru; lanca excecao se invalido/expirado/revogado. */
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

    @Transactional
    public void revogar(String rawToken) {
        tokenRepo.findByTokenHash(hash(rawToken)).ifPresent(t -> {
            t.setRevogado(true);
            tokenRepo.save(t);
        });
    }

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
