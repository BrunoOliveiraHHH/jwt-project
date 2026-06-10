package com.example.auth.repository;

import com.example.auth.entity.Token;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Repositorio de acesso a dados da entidade {@link Token}.
 *
 * <p>Suporta o gerenciamento dos refresh tokens opacos: a busca e feita sempre
 * pelo hash SHA-256 do token (e nunca pelo valor cru), permitindo validar,
 * rotacionar e revogar tokens.</p>
 */
public interface TokenRepository extends JpaRepository<Token, Long> {
    /**
     * Busca um refresh token pelo seu hash SHA-256.
     *
     * @param tokenHash o hash do refresh token a localizar
     * @return um {@link Optional} com o token, ou vazio se nenhum corresponder
     */
    Optional<Token> findByTokenHash(String tokenHash);
}
