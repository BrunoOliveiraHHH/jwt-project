package com.example.auth.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Configuracao de seguranca HTTP do servico de autenticacao.
 *
 * <p>Como este servico apenas emite tokens (e nao valida JWTs de entrada), a
 * cadeia de filtros e stateless, sem sessao e sem CSRF. Os endpoints de
 * autenticacao ({@code /auth/**}), o JWKS ({@code /.well-known/**}) e o health
 * check sao publicos; qualquer outra rota exige autenticacao. Tambem expoe o
 * {@link PasswordEncoder} BCrypt usado na verificacao das senhas.</p>
 */
@Configuration
public class SecurityConfig {

    /**
     * Define a cadeia de filtros de seguranca: habilita CORS, desabilita CSRF,
     * configura a politica de sessao como STATELESS e libera os endpoints
     * publicos de autenticacao, JWKS e health, exigindo autenticacao no resto.
     *
     * @param http o builder de seguranca HTTP fornecido pelo Spring Security
     * @return a {@link SecurityFilterChain} configurada
     * @throws Exception se a construcao da cadeia de filtros falhar
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .cors(org.springframework.security.config.Customizer.withDefaults())
            .csrf(csrf -> csrf.disable())
            .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/auth/**", "/.well-known/**", "/actuator/health").permitAll()
                .anyRequest().authenticated());
        return http.build();
    }

    /**
     * Expoe o codificador de senhas BCrypt usado para comparar a senha informada
     * no login com o hash armazenado na tabela {@code usuario}.
     *
     * @return uma instancia de {@link BCryptPasswordEncoder}
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
