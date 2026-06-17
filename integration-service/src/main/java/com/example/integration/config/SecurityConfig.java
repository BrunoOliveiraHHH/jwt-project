package com.example.integration.config;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationManagerResolver;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationProvider;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtIssuerAuthenticationManagerResolver;
import org.springframework.security.web.SecurityFilterChain;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Configuracao de seguranca do integration-service.
 *
 * <p>Configura o servico como um <em>OAuth2 Resource Server</em> <strong>multi-issuer</strong>:
 * valida tanto os JWTs do {@code auth-service} (login local, claim {@code roles} ja prefixada
 * com {@code ROLE_}) quanto os do <strong>Keycloak</strong> (login externo, roles em
 * {@code realm_access.roles}). O {@link JwtIssuerAuthenticationManagerResolver} seleciona o
 * decoder/converter pela claim {@code iss}. A seguranca por metodo ({@link EnableMethodSecurity})
 * suporta {@code @PreAuthorize("hasRole('ADMIN')")} no endpoint de importacao.</p>
 */
@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    /** Issuer (claim {@code iss}) dos tokens internos emitidos pelo auth-service. */
    @Value("${auth.issuer:auth-service}")
    private String authIssuer;

    /** URL do JWKS do auth-service (validacao da assinatura RS256 dos tokens internos). */
    @Value("${auth.jwks-uri:http://localhost:8081/.well-known/jwks.json}")
    private String authJwksUri;

    /** Issuer (claim {@code iss}) dos tokens do Keycloak. */
    @Value("${keycloak.issuer-uri:http://localhost:8180/realms/jwt-realm}")
    private String keycloakIssuer;

    /** URL do JWKS do Keycloak (validacao da assinatura dos tokens externos). */
    @Value("${keycloak.jwks-uri:http://localhost:8180/realms/jwt-realm/protocol/openid-connect/certs}")
    private String keycloakJwksUri;

    /**
     * Define a cadeia de filtros de seguranca HTTP.
     *
     * @param http o builder de seguranca HTTP fornecido pelo Spring Security
     * @return a {@link SecurityFilterChain} construida
     * @throws Exception se ocorrer erro ao construir a cadeia de filtros
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .cors(org.springframework.security.config.Customizer.withDefaults())
            .csrf(csrf -> csrf.disable())
            .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/actuator/health").permitAll()
                .anyRequest().authenticated())
            .oauth2ResourceServer(oauth -> oauth
                .authenticationManagerResolver(authenticationManagerResolver()));
        return http.build();
    }

    /**
     * Resolve o {@link AuthenticationManager} adequado a partir da claim {@code iss} do token,
     * suportando dois emissores: o auth-service interno e o Keycloak externo.
     *
     * @return o resolver multi-issuer
     */
    @Bean
    public AuthenticationManagerResolver<HttpServletRequest> authenticationManagerResolver() {
        // --- Emissor interno (auth-service): claim "roles" ja vem como ROLE_ADMIN, ROLE_USER ---
        NimbusJwtDecoder internalDecoder = NimbusJwtDecoder.withJwkSetUri(authJwksUri).build();
        JwtAuthenticationProvider internalProvider = new JwtAuthenticationProvider(internalDecoder);
        internalProvider.setJwtAuthenticationConverter(internalConverter());

        // --- Emissor externo (Keycloak): roles em realm_access.roles, sem prefixo ---
        NimbusJwtDecoder keycloakDecoder = NimbusJwtDecoder.withJwkSetUri(keycloakJwksUri).build();
        keycloakDecoder.setJwtValidator(JwtValidators.createDefaultWithIssuer(keycloakIssuer));
        JwtAuthenticationProvider keycloakProvider = new JwtAuthenticationProvider(keycloakDecoder);
        keycloakProvider.setJwtAuthenticationConverter(keycloakConverter());

        Map<String, AuthenticationManager> byIssuer = new HashMap<>();
        byIssuer.put(authIssuer, internalProvider::authenticate);
        byIssuer.put(keycloakIssuer, keycloakProvider::authenticate);

        return new JwtIssuerAuthenticationManagerResolver(
                (AuthenticationManagerResolver<String>) byIssuer::get);
    }

    /**
     * Conversor para tokens do auth-service: le a claim {@code roles} (valores ja em
     * {@code ROLE_ADMIN}/{@code ROLE_USER}) e a usa como authorities sem prefixo adicional.
     */
    private JwtAuthenticationConverter internalConverter() {
        JwtGrantedAuthoritiesConverter authorities = new JwtGrantedAuthoritiesConverter();
        authorities.setAuthoritiesClaimName("roles");
        authorities.setAuthorityPrefix("");
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(authorities);
        return converter;
    }

    /**
     * Conversor para tokens do Keycloak: le {@code realm_access.roles} e prefixa cada papel
     * com {@code ROLE_}, alinhando com {@code hasRole('ADMIN')}. O principal passa a ser o
     * {@code preferred_username}.
     */
    private JwtAuthenticationConverter keycloakConverter() {
        Converter<Jwt, Collection<GrantedAuthority>> authorities = jwt -> {
            Map<String, Object> realmAccess = jwt.getClaimAsMap("realm_access");
            if (realmAccess == null) {
                return List.of();
            }
            Object roles = realmAccess.get("roles");
            if (!(roles instanceof Collection<?> roleList)) {
                return List.of();
            }
            return roleList.stream()
                    .map(Object::toString)
                    .map(r -> (GrantedAuthority) new SimpleGrantedAuthority("ROLE_" + r))
                    .toList();
        };
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(authorities);
        converter.setPrincipalClaimName("preferred_username");
        return converter;
    }

    /**
     * Expoe o codificador de senhas BCrypt usado para gerar o hash da senha padrao dos
     * usuarios importados.
     *
     * @return uma instancia de {@link BCryptPasswordEncoder}
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
