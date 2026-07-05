package com.clinica.api.Config;

import java.util.Arrays;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import lombok.RequiredArgsConstructor;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final UserDetailServiceImpl userDetailsService;
    
    // Inyectamos tu filtro personalizado que revisará si la petición trae un Token JWT válido
    private final JwtAuthenticationFilter jwtAuthFilter; 

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            // 1. DESACTIVAR CSRF: Como nuestro frontend (Cloudflare) y backend (Azure) están en servidores distintos, 
            // no usamos cookies de sesión tradicionales. Desactivar esto permite procesar métodos POST, PUT y DELETE.
            .csrf(csrf -> csrf.disable())
            
            // 2. ACTIVAR CORS: Le decimos a Spring que use las reglas que definimos abajo en el método corsConfigurationSource()
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            
            // 3. REGLAS DE TRÁFICO: Aquí definimos quién entra a dónde.
            .authorizeHttpRequests(auth -> auth
                // Rutas públicas: Cualquiera puede entrar a loguearse o registrarse sin tener token
                .requestMatchers("/api/auth/**").permitAll() 
                .requestMatchers("/api/usuarios/registro").permitAll()
                
                // ════ CRUCIAL: Preflight CORS (OPTIONS) sin autenticación ════
                // El navegador envía OPTIONS antes de cada POST/PUT/DELETE para preguntar
                // si el servidor acepta el origen. Si OPTIONS requiere token, el navegador
                // recibe un 403 y bloquea la petición real. Esta regla debe ir ANTES
                // de .anyRequest().authenticated().
                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                
                // Rutas protegidas por rol: Solo los usuarios con el rol "ADMINISTRADOR" pueden tocar estas rutas
                .requestMatchers("/api/admin/**").hasAnyAuthority("ADMINISTRADOR")

                // HU-37: "Mis Citas" es un listado personal — exclusivo del rol ESTUDIANTES
                .requestMatchers(HttpMethod.GET, "/api/citas/estudiante/**").hasAuthority("ESTUDIANTES")

                // HU-37: el agendamiento ya lo usan Admin/Recepción (agendan por el estudiante);
                // se SUMA acceso para ESTUDIANTES (auto-agendamiento), sin quitarle el acceso a los roles existentes.
                .requestMatchers(HttpMethod.POST, "/api/citas/agendar")
                    .hasAnyAuthority("ESTUDIANTES", "ADMINISTRADOR", "RECEPCIONISTA")
                
                // El candado final: Cualquier otra ruta que no esté en la lista anterior, exige un Token JWT válido
                .anyRequest().authenticated()
            )
            
            // 4. SESIONES SIN ESTADO: Le indicamos a Spring que no guarde sesiones en la memoria del servidor. 
            // Cada petición es independiente y debe traer su propio token para ser validada (Arquitectura REST pura).
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            
            // 5. INTERCEPCIÓN DEL TOKEN: Antes de que Spring intente validar un usuario con contraseña, 
            // metemos nuestro filtro JWT para que intercepte la petición, lea el token del encabezado y dé el pase de entrada.
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class); 

        http.authenticationProvider(authenticationProvider());
        return http.build();
    }

    // ==============================================================================================
    // CONFIGURACIÓN DEL PUENTE CON EL FRONTEND (CORS)
    // ==============================================================================================
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        
        // Aquí autorizamos a tus compañeros de equipo para que puedan consumir la API.
        // ADVERTENCIA: Reemplaza la URL de Cloudflare por la que ellos estén usando.
        configuration.setAllowedOrigins(Arrays.asList(
            "https://clinica-j1-front-end.pages.dev", // La URL real de producción en Cloudflare
            "https://backend-clinica.calmfield-682bb0dc.southcentralus.azurecontainerapps.io",
            "http://localhost:4321",              
            "http://localhost:5173"                 
        ));
        
        // Permitimos todos los métodos HTTP necesarios para un CRUD
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"));
        
        // Permitimos que el frontend envíe encabezados especiales (vital para mandar el 'Authorization: Bearer <token>')
        configuration.setAllowedHeaders(Arrays.asList("Authorization", "Content-Type", "Origin", "Accept"));
        configuration.setAllowCredentials(true);

        // Aplicamos esta regla a todas las rutas de nuestra API (/**)
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration); 
        return source;
    }

    // ==============================================================================================
    // PROVEEDORES DE AUTENTICACIÓN
    // ==============================================================================================
    
    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        // Este objeto es el que va a la base de datos a buscar al usuario mediante el userDetailsService
        // y compara la contraseña encriptada usando el passwordEncoder.
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        // Es el gerente general de seguridad de Spring; se encarga de administrar todo el proceso de login.
        return authConfig.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        // Usamos BCrypt, el algoritmo estándar de la industria, para que las contraseñas 
        // se guarden como un texto ilegible (hash) en PostgreSQL.
        return new BCryptPasswordEncoder();
    }
}
