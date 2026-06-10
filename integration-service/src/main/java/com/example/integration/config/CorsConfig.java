package com.example.integration.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

/**
 * Configuracao de CORS do integration-service.
 *
 * <p>Define as origens, metodos e cabecalhos permitidos para requisicoes cross-origin,
 * aplicando a configuracao a todos os endpoints ({@code /**}). E consumida pela cadeia de
 * seguranca (que habilita o CORS via {@code Customizer.withDefaults()}).
 */
@Configuration
public class CorsConfig {

    /** Lista de origens permitidas para CORS (propriedade {@code cors.allowed-origins}; padrao {@code http://localhost:9000}). */
    @Value("${cors.allowed-origins:http://localhost:9000}")
    private List<String> allowedOrigins;

    /**
     * Cria a fonte de configuracao de CORS aplicada a todas as rotas.
     *
     * <p>Permite as origens configuradas, os metodos {@code GET, POST, PUT, DELETE, OPTIONS}
     * e todos os cabecalhos.
     *
     * @return a fonte de configuracao de CORS registrada para {@code /**}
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
