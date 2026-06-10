package com.example.crud.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

/**
 * Configuracao de CORS do servico.
 *
 * <p>Define as origens, metodos e cabecalhos permitidos para requisicoes cross-origin,
 * aplicados a todos os caminhos. Esta fonte de configuracao e utilizada pela cadeia de
 * seguranca definida em {@code SecurityConfig}.</p>
 */
@Configuration
public class CorsConfig {

    /**
     * Lista de origens permitidas para CORS, configuravel via propriedade
     * {@code cors.allowed-origins} (padrao {@code http://localhost:9000}).
     */
    @Value("${cors.allowed-origins:http://localhost:9000}")
    private List<String> allowedOrigins;

    /**
     * Cria a fonte de configuracao de CORS aplicada a todos os caminhos ({@code /**}).
     *
     * @return a {@link CorsConfigurationSource} com as origens, metodos e cabecalhos permitidos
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
