package com.example.crud.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Configuracao de seguranca do servico.
 *
 * <p>Configura a aplicacao como um OAuth2 Resource Server, validando os JWTs recebidos
 * contra o JWKS do auth-service. A sessao e stateless, CSRF e desabilitado e o CORS usa
 * a configuracao padrao (definida em {@code CorsConfig}). A leitura ({@code GET}) exige
 * autenticacao e as operacoes de escrita exigem o papel ADMIN (via
 * {@code @PreAuthorize}, habilitado por {@link EnableMethodSecurity}).</p>
 */
@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    /**
     * Define a cadeia de filtros de seguranca HTTP.
     *
     * <p>Libera {@code /actuator/health}, exige autenticacao para as demais requisicoes
     * e configura o resource server JWT com o conversor de authorities customizado.</p>
     *
     * @param http o builder de configuracao de seguranca HTTP
     * @return a {@link SecurityFilterChain} construida
     * @throws Exception se ocorrer erro na construcao da cadeia de filtros
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .cors(org.springframework.security.config.Customizer.withDefaults())
            .csrf(csrf -> csrf.disable())
            .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/actuator/health").permitAll()
                .requestMatchers(HttpMethod.GET, "/usuarios/**", "/perfis/**").authenticated()
                .anyRequest().authenticated()
            )
            .oauth2ResourceServer(oauth -> oauth
                .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter())));
        return http.build();
    }

    /**
     * Le a claim "roles" do JWT (valores ja vem como ROLE_ADMIN, ROLE_USER)
     * e converte em authorities sem prefixo adicional.
     *
     * @return o {@link JwtAuthenticationConverter} configurado para ler a claim {@code roles} sem prefixo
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
     * Fornece o codificador de senhas usado em toda a aplicacao.
     *
     * @return uma instancia de {@link BCryptPasswordEncoder} para hashing de senhas
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
