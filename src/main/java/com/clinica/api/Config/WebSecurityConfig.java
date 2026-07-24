package com.clinica.api.Config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import lombok.RequiredArgsConstructor;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity 
@RequiredArgsConstructor
public class WebSecurityConfig {
    
    private final JwtAuthenticationFilter jwtAuthFilter; 
    private final DaoAuthenticationProvider authenticationProvider; // Inyectado automáticamente desde SecurityBeansConfig

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            
            // Usar Customizer.withDefaults() le dice a Spring que busque automáticamente 
            // el Bean 'corsConfigurationSource' que creaste en tu archivo CorsConfig.java
            .cors(Customizer.withDefaults()) 
            
            .authorizeHttpRequests(auth -> auth
                // Rutas públicas y CORS Preflight
                .requestMatchers("/api/auth/**", "/api/usuarios/registro").permitAll()
                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                // Swagger UI — solo accesible en dev (deshabilitado en prod via properties)
                .requestMatchers("/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**").permitAll()
                
                // Rutas protegidas por rol de Administrador
                .requestMatchers("/api/admin/**", "/api/reportes/**", "/api/auditoria/**").hasAnyAuthority("ADMINISTRADOR")

                // HU-37: "Mis Citas" es un listado personal — exclusivo del rol ESTUDIANTES
                .requestMatchers(HttpMethod.GET, "/api/citas/estudiante/**").hasAuthority("ESTUDIANTES")

                // HU-37: Agendamiento de citas multirrol
                .requestMatchers(HttpMethod.POST, "/api/citas/agendar")
                    .hasAnyAuthority("ESTUDIANTES", "ADMINISTRADOR", "RECEPCIONISTA")
                
                // El candado final
                .anyRequest().authenticated()
            )
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authenticationProvider(authenticationProvider) 
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class); 

        return http.build();
    }
}//Cambios nuevos