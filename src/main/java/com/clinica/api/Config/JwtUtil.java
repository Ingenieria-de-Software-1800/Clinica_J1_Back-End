package com.clinica.api.Config;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import org.springframework.stereotype.Component;

import com.clinica.api.Models.UsuarioModel;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

@Component
public class JwtUtil {

    // Llave secreta segura de 256 bits para firmar los tokens
    private final Key SECRET_KEY = Keys.secretKeyFor(SignatureAlgorithm.HS256);
    
    // Tiempo de vida del token: 24 horas en milisegundos
    private final long EXPIRATION_TIME = 86400000; 

    public String generarToken(UsuarioModel usuario) {
        Map<String, Object> claims = new HashMap<>();
        // Metemos el rol dentro del token para que el Front-End o los filtros lo lean fácilmente
        claims.put("rol", usuario.getRol().getNombrerol());

        return Jwts.builder()
                .setClaims(claims)
                .setSubject(usuario.getCorreoInstitucional())
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION_TIME))
                .signWith(SECRET_KEY)
                .compact();
    }

}
