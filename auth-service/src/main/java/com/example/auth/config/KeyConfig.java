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

    @Bean
    public RSAKey rsaKey() throws Exception {
        return new RSAKeyGenerator(2048)
                .keyID("auth-key-1")
                .generate();
    }

    @Bean
    public JWKSet jwkSet(RSAKey rsaKey) {
        // Apenas a parte publica e exposta
        return new JWKSet(rsaKey.toPublicJWK());
    }
}
