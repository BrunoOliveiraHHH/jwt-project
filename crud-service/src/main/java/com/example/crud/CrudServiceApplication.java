package com.example.crud;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Classe de inicializacao do crud-service.
 *
 * <p>Este servico e o dono do schema do banco de dados (criado e versionado via
 * migrations Flyway em {@code src/main/resources/db/migration}) e expoe operacoes
 * REST de CRUD para as entidades {@code Usuario}, {@code Perfil} e {@code Token}
 * nos caminhos {@code /usuarios}, {@code /perfis} e {@code /tokens}.</p>
 *
 * <p>Atua como um OAuth2 Resource Server: valida os JWTs recebidos contra o JWKS
 * do auth-service (configurado via {@code jwk-set-uri}). Operacoes de escrita
 * exigem o papel ADMIN.</p>
 */
@SpringBootApplication
public class CrudServiceApplication {
    /**
     * Ponto de entrada da aplicacao Spring Boot.
     *
     * @param args argumentos de linha de comando repassados ao contexto Spring
     */
    public static void main(String[] args) {
        SpringApplication.run(CrudServiceApplication.class, args);
    }
}
