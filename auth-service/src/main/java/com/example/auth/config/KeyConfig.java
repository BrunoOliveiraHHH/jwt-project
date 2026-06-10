package com.example.auth.config;

import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.gen.RSAKeyGenerator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Gera um par de chaves RSA em memoria no startup (RS256).
 * - A chave privada assina os access tokens.
 * - A chave publica e exposta via JWKS (/.well-known/jwks.json).
 *
 * Para producao, troque por chaves persistidas (keystore/PEM/secret),
 * caso contrario as chaves giram a cada reinicio e invalidam tokens emitidos.
 */
@Configuration
public class KeyConfig {

    /**
     * Gera, no startup, o par de chaves RSA de 2048 bits usado para assinar os
     * access tokens. O {@code kid} fixo {@code auth-key-1} identifica a chave no
     * cabecalho dos JWTs e na entrada correspondente do JWKS.
     *
     * @return o par de chaves RSA (partes publica e privada)
     * @throws Exception se a geracao da chave falhar
     */
    @Bean
    public RSAKey rsaKey() throws Exception {
        return new RSAKeyGenerator(2048)
                .keyID("auth-key-1")
                .generate();
    }

    /**
     * Monta o conjunto JWKS contendo apenas a parte publica da chave RSA, para
     * ser publicado em {@code /.well-known/jwks.json} e consumido pelos resource
     * servers na validacao das assinaturas.
     *
     * @param rsaKey o par de chaves RSA gerado por {@link #rsaKey()}
     * @return o {@link JWKSet} com somente a chave publica
     */
    @Bean
    public JWKSet jwkSet(RSAKey rsaKey) {
        // Apenas a parte publica e exposta
        return new JWKSet(rsaKey.toPublicJWK());
    }
}
