package com.example.auth.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

/**
 * Configuracao de CORS do servico de autenticacao.
 *
 * <p>Define quais origens (front-ends) podem chamar os endpoints de
 * autenticacao a partir do navegador, alem dos metodos e cabecalhos permitidos.
 * A fonte de configuracao aqui criada e aplicada pela cadeia de seguranca
 * (ver {@code SecurityConfig}).</p>
 */
@Configuration
public class CorsConfig {

    /** Origens permitidas para requisicoes CORS; default {@code http://localhost:9000}. */
    @Value("${cors.allowed-origins:http://localhost:9000}")
    private List<String> allowedOrigins;

    /**
     * Cria a fonte de configuracao CORS aplicada a todos os caminhos ({@code /**}),
     * liberando as origens configuradas e os metodos HTTP usados pela API.
     *
     * @return a {@link CorsConfigurationSource} a ser usada pela cadeia de seguranca
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration cfg = new CorsConfiguration();
        cfg.setAllowedOrigins(allowedOrigins);
        cfg.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        cfg.setAllowedHeaders(List.of("*"));
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", cfg);
        return source;
    }
}
