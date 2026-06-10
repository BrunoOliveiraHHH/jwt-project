package com.example.integration.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Configuracao de seguranca do integration-service.
 *
 * <p>Configura o servico como um <em>OAuth2 Resource Server</em> que valida JWTs (via o
 * JWKS do auth-service), define a aplicacao como stateless, desabilita CSRF e habilita a
 * seguranca por metodo ({@link EnableMethodSecurity}) para suportar
 * {@code @PreAuthorize("hasRole('ADMIN')")} no endpoint de importacao. Tambem mapeia a
 * claim {@code roles} do JWT para as authorities do Spring Security.
 */
@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    /**
     * Define a cadeia de filtros de seguranca HTTP.
     *
     * <p>Habilita CORS com os padroes configurados, desabilita CSRF, torna as sessoes
     * stateless, libera {@code /actuator/health} e exige autenticacao para as demais
     * requisicoes, validando os JWTs como resource server com o conversor de authorities
     * customizado.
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
                .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter())));
        return http.build();
    }

    /**
     * Cria o conversor que extrai as authorities do JWT a partir da claim {@code roles}.
     *
     * <p>Usa prefixo de authority vazio (sem o prefixo {@code SCOPE_} padrao), de modo que
     * os valores da claim {@code roles} sejam usados diretamente como roles.
     *
     * @return o {@link JwtAuthenticationConverter} configurado para a claim {@code roles}
     */
    private JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtGrantedAuthoritiesConverter authorities = new JwtGrantedAuthoritiesConverter();
        authorities.setAuthoritiesClaimName("roles");
        authorities.setAuthorityPrefix("");
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(authorities);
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
