package com.example.integration;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Classe de bootstrap do integration-service.
 *
 * <p>Este microsservico Spring Boot 4 / Java 21 e responsavel por importar usuarios a
 * partir de um arquivo CSV, gravando os registros DIRETAMENTE no banco PostgreSQL
 * compartilhado via {@code JdbcTemplate} (sem usar JPA e sem passar pelo crud-service).
 *
 * <p>Atua como um <em>OAuth2 Resource Server</em>, validando os JWTs emitidos atraves do
 * JWKS exposto pelo auth-service. O endpoint de importacao
 * {@code POST /integration/import/usuarios} exige a role {@code ADMIN}.
 */
@SpringBootApplication
public class IntegrationServiceApplication {
    /**
     * Ponto de entrada da aplicacao; inicializa o contexto Spring Boot.
     *
     * @param args argumentos de linha de comando repassados ao Spring Boot
     */
    public static void main(String[] args) {
        SpringApplication.run(IntegrationServiceApplication.class, args);
    }
}
