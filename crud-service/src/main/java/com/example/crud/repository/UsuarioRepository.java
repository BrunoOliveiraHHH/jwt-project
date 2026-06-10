package com.example.crud.repository;

import com.example.crud.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Repositorio Spring Data JPA para a entidade {@link Usuario}.
 *
 * <p>Fornece as operacoes CRUD padrao alem de consultas derivadas pelo login do usuario.</p>
 */
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    /**
     * Busca um usuario pelo seu login.
     *
     * @param login o login do usuario
     * @return um {@link Optional} contendo o usuario, se encontrado
     */
    Optional<Usuario> findByLogin(String login);

    /**
     * Verifica se ja existe um usuario com o login informado.
     *
     * @param login o login do usuario
     * @return {@code true} se existir um usuario com esse login
     */
    boolean existsByLogin(String login);
}
