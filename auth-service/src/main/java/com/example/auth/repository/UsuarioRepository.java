package com.example.auth.repository;

import com.example.auth.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Repositorio de acesso a dados da entidade {@link Usuario}.
 *
 * <p>Fornece operacoes de consulta usadas no fluxo de autenticacao, em especial
 * a busca do usuario pelo login para validacao de credenciais e a busca por id
 * durante a renovacao (refresh) dos tokens.</p>
 */
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    /**
     * Busca um usuario pelo seu login unico.
     *
     * @param login o login informado na autenticacao
     * @return um {@link Optional} com o usuario, ou vazio se nenhum corresponder
     */
    Optional<Usuario> findByLogin(String login);
}
