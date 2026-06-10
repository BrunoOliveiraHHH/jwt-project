package com.example.auth.service;

import com.example.auth.entity.Perfil;
import com.example.auth.entity.Usuario;
import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.RSASSASigner;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@Service
public class JwtService {

    private final RSAKey rsaKey;

    @Value("${jwt.issuer}")
    private String issuer;

    @Value("${jwt.access-token-ttl}")
    private long accessTtlSeconds;

    public JwtService(RSAKey rsaKey) {
        this.rsaKey = rsaKey;
    }

    public long getAccessTtlSeconds() {
        return accessTtlSeconds;
    }

    /**
     * Gera um access token JWT assinado com RS256.
     * A claim "roles" ja vem prefixada (ROLE_ADMIN, ROLE_USER) para os resource servers.
     */
    public String gerarAccessToken(Usuario usuario) {
        try {
            Instant agora = Instant.now();
            List<String> roles = usuario.getPerfis().stream()
                    .map(Perfil::getNome)
                    .map(n -> "ROLE_" + n)
                    .toList();

            JWTClaimsSet claims = new JWTClaimsSet.Builder()
                    .issuer(issuer)
                    .subject(usuario.getLogin())
                    .claim("uid", usuario.getId())
                    .claim("nome", usuario.getNome())
                    .claim("roles", roles)
                    .issueTime(Date.from(agora))
                    .expirationTime(Date.from(agora.plusSeconds(accessTtlSeconds)))
                    .jwtID(UUID.randomUUID().toString())
                    .build();

            JWSHeader header = new JWSHeader.Builder(JWSAlgorithm.RS256)
                    .keyID(rsaKey.getKeyID())
                    .type(com.nimbusds.jose.JOSEObjectType.JWT)
                    .build();

            SignedJWT jwt = new SignedJWT(header, claims);
            jwt.sign(new RSASSASigner(rsaKey.toPrivateKey()));
            return jwt.serialize();
        } catch (JOSEException e) {
            throw new IllegalStateException("Falha ao gerar access token", e);
        }
    }
}
