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

/**
 * Servico responsavel por gerar os access tokens JWT assinados com RSA (RS256).
 *
 * <p>Usa a chave privada do par RSA gerado no startup para assinar os tokens,
 * cujo {@code kid} aponta para a chave publica publicada no JWKS. As claims
 * incluem emissor, subject (login), id do usuario, nome e as roles prefixadas
 * com {@code ROLE_}, alem dos tempos de emissao e expiracao.</p>
 */
@Service
public class JwtService {

    /** Par de chaves RSA cuja parte privada assina os tokens (kid {@code auth-key-1}). */
    private final RSAKey rsaKey;

    /** Emissor (claim {@code iss}) atribuido aos access tokens. */
    @Value("${jwt.issuer}")
    private String issuer;

    /** Tempo de vida do access token, em segundos (900s). */
    @Value("${jwt.access-token-ttl}")
    private long accessTtlSeconds;

    /**
     * Cria o servico injetando o par de chaves RSA usado na assinatura.
     *
     * @param rsaKey o par de chaves RSA gerado pela configuracao de chaves
     */
    public JwtService(RSAKey rsaKey) {
        this.rsaKey = rsaKey;
    }

    /**
     * Retorna o tempo de vida configurado para os access tokens.
     *
     * @return o TTL do access token em segundos
     */
    public long getAccessTtlSeconds() {
        return accessTtlSeconds;
    }

    /**
     * Gera um access token JWT assinado com RS256.
     * A claim "roles" ja vem prefixada (ROLE_ADMIN, ROLE_USER) para os resource servers.
     *
     * <p>O token carrega as claims {@code iss}, {@code sub} (login), {@code uid},
     * {@code nome}, {@code roles}, {@code iat}, {@code exp} e {@code jti}, e e
     * assinado com a chave privada RSA, com o {@code kid} no cabecalho.</p>
     *
     * @param usuario o usuario autenticado para o qual o token sera emitido
     * @return o access token JWT serializado (formato compacto)
     * @throws IllegalStateException se ocorrer falha ao assinar/gerar o token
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
