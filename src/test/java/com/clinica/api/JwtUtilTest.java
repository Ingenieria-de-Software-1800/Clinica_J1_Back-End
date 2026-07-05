package com.clinica.api;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.util.ReflectionTestUtils;

import com.clinica.api.Config.JwtUtil;
import com.clinica.api.Models.ModuloUsuarios.RolModel;
import com.clinica.api.Models.ModuloUsuarios.UsuarioModel;

class JwtUtilTest {

    private JwtUtil jwtUtil;
    private UsuarioModel usuarioMock;
    private UserDetails userDetailsMock;

    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil();
        // Inyectamos el secreto a la fuerza para la prueba (simulando el @Value)
        ReflectionTestUtils.setField(jwtUtil, "SECRET", "413F4428472B4B6250655368566D5970337336763979244226452948404D6351");

        // Preparamos un usuario de prueba
        RolModel rol = new RolModel();
        rol.setNombrerol("RECEPCIONISTA");

        usuarioMock = new UsuarioModel();
        usuarioMock.setCorreoInstitucional("recepcion.clinica@unah.hn");
        usuarioMock.setRol(rol);

        userDetailsMock = new User(
            "recepcion.clinica@unah.hn", 
            "password123", 
            Collections.emptyList()
        );
    }

    @Test
    void generarToken_DebeRetornarUnTokenValidoConElCorreo() {
        String token = jwtUtil.generarToken(usuarioMock);
        
        assertNotNull(token);
        assertFalse(token.isEmpty());
        
        // Verificamos que el token se pueda abrir y contenga el correo correcto
        String correoExtraido = jwtUtil.extractUsername(token);
        assertEquals("recepcion.clinica@unah.hn", correoExtraido);
    }

    @Test
    void isTokenValid_DebeRetornarTrueParaElUsuarioCorrecto() {
        String token = jwtUtil.generarToken(usuarioMock);
        
        boolean esValido = jwtUtil.isTokenValid(token, userDetailsMock);
        assertTrue(esValido);
    }
}