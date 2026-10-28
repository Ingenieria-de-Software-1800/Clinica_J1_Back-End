package com.clinica.api.Config;

import java.util.Arrays;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

/**
 * Responsabilidad única: definir las reglas de Cross-Origin Resource Sharing (CORS).
 *
 * Esta clase sólo cambia cuando cambia un origen permitido, un método HTTP,
 * o un header autorizado. No conoce nada de JWT, de roles ni de contraseñas.
 */
@Configuration
public class CorsConfig {

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();

        configuration.setAllowedOrigins(Arrays.asList(
            "https://clinica-j1-front-end.pages.dev",
            "https://frontend-clinica.calmfield-682bb0dc.southcentralus.azurecontainerapps.io",
            "http://localhost:4321",
            "http://localhost:4200"
        ));

        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"));

        // 'Authorization' es crítico: sin él el frontend no puede enviar el token JWT.
        configuration.setAllowedHeaders(Arrays.asList("Authorization", "Content-Type", "Origin", "Accept"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}