package com.example.crud.repository;

import com.example.crud.entity.Token;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repositorio Spring Data JPA para a entidade {@link Token}.
 *
 * <p>Fornece as operacoes CRUD padrao alem de consulta dos tokens de um usuario.</p>
 */
public interface TokenRepository extends JpaRepository<Token, Long> {
    /**
     * Lista todos os tokens pertencentes a um usuario.
     *
     * @param usuarioId o identificador do usuario
     * @return a lista de tokens do usuario (possivelmente vazia)
     */
    List<Token> findByUsuarioId(Long usuarioId);
}
