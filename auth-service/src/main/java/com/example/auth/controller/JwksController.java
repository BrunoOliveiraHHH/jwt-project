package com.example.auth.controller;

import com.nimbusds.jose.jwk.JWKSet;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Expoe a chave publica no formato JWKS para que os resource servers
 * (crud-service, integration-service) validem os access tokens RS256.
 */
@RestController
public class JwksController {

    /** Conjunto JWKS contendo apenas a chave publica RSA usada na validacao dos JWTs. */
    private final JWKSet jwkSet;

    /**
     * Cria o controller injetando o conjunto JWKS publicavel.
     *
     * @param jwkSet o conjunto de chaves publicas (somente parte publica)
     */
    public JwksController(JWKSet jwkSet) {
        this.jwkSet = jwkSet;
    }

    /**
     * Retorna o documento JWKS em {@code /.well-known/jwks.json} para que os
     * resource servers obtenham a chave publica e validem as assinaturas RS256.
     *
     * @return o JWKS serializado como um mapa JSON
     */
    @GetMapping("/.well-known/jwks.json")
    public Map<String, Object> keys() {
        return jwkSet.toJSONObject();
    }
}
