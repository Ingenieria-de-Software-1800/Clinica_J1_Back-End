package com.clinica.api.Config;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import com.clinica.api.Models.ModuloUsuarios.UsuarioModel;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

@Component
public class JwtUtil {

    // Extraemos la llave de las propiedades de forma profesional
    @Value("${jwt.secret}")
    private  String SECRET;
    // Generamos la llave real usando el texto inyectado
    private Key getSignInKey() {
        byte[] keyBytes = Decoders.BASE64.decode(SECRET.trim());//
        return Keys.hmacShaKeyFor(keyBytes);
    }

    public String generarToken(UsuarioModel usuario) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("rol", usuario.getRol().getNombrerol());

        return Jwts.builder()
                .setClaims(claims)
                .setSubject(usuario.getCorreoInstitucional())
                .setIssuedAt(new Date(System.currentTimeMillis()))
                // 24 horas
                .setExpiration(new Date(System.currentTimeMillis() + 86400000))
                .signWith(getSignInKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    public boolean isTokenValid(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        return (username.equals(userDetails.getUsername())) && !isTokenExpired(token);
    }

    private boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    private Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    private Claims extractAllClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSignInKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    public String extractRol(String token) {
    return extractClaim(token, claims -> claims.get("rol", String.class));
    }   
}