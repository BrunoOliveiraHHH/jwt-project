package com.example.crud.repository;

import com.example.crud.entity.Perfil;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Repositorio Spring Data JPA para a entidade {@link Perfil}.
 *
 * <p>Fornece as operacoes CRUD padrao alem de consultas derivadas pelo nome do perfil.</p>
 */
public interface PerfilRepository extends JpaRepository<Perfil, Long> {
    /**
     * Busca um perfil pelo seu nome.
     *
     * @param nome o nome do perfil
     * @return um {@link Optional} contendo o perfil, se encontrado
     */
    Optional<Perfil> findByNome(String nome);

    /**
     * Verifica se ja existe um perfil com o nome informado.
     *
     * @param nome o nome do perfil
     * @return {@code true} se existir um perfil com esse nome
     */
    boolean existsByNome(String nome);
}
