package com.example.auth;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Classe de inicializacao (bootstrap) do servico de autenticacao.
 *
 * <p>Este e o ponto de entrada da aplicacao Spring Boot responsavel por
 * autenticar usuarios contra a base PostgreSQL compartilhada, emitir access
 * tokens JWT assinados com RSA (RS256), expor a chave publica via JWKS em
 * {@code /.well-known/jwks.json} e gerenciar refresh tokens opacos.</p>
 */
@SpringBootApplication
public class AuthServiceApplication {
    /**
     * Ponto de entrada da aplicacao; delega ao Spring Boot a criacao do
     * contexto, o scan de componentes e a inicializacao do servidor web.
     *
     * @param args argumentos de linha de comando repassados ao Spring Boot
     */
    public static void main(String[] args) {
        SpringApplication.run(AuthServiceApplication.class, args);
    }
}
