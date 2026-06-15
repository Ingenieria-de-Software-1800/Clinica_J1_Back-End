package com.clinica.api.Config;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import com.clinica.api.Models.UsuarioModel;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

@Component
public class JwtUtil {

    // Llave secreta segura de 256 bits para firmar los tokens
    private final Key SECRET_KEY = Keys.secretKeyFor(SignatureAlgorithm.HS256);
    
    // Tiempo de vida del token: 24 horas en milisegundos
    private final long EXPIRATION_TIME = 86400000; 

    // --- MÉTODO EXISTENTE (CREAR TOKEN) ---
    public String generarToken(UsuarioModel usuario) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("rol", usuario.getRol().getNombrerol());

        return Jwts.builder()
                .setClaims(claims)
                .setSubject(usuario.getCorreoInstitucional())
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION_TIME))
                .signWith(SECRET_KEY)
                .compact();
    }

    // --- NUEVOS MÉTODOS (LEER Y VALIDAR TOKEN) ---

    // 1. Extraer el correo institucional (Subject) del token
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    // 2. Validar que el token pertenezca al usuario y no esté vencido
    public boolean isTokenValid(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        return (username.equals(userDetails.getUsername())) && !isTokenExpired(token);
    }

    // 3. Verificar si la fecha actual ya superó la fecha de expiración del token
    private boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    // 4. Extraer la fecha de expiración
    private Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    // 5. Herramienta genérica para extraer un dato específico
    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    // 6. El motor real que abre el candado del token usando tu SECRET_KEY
    private Claims extractAllClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(SECRET_KEY)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
}
