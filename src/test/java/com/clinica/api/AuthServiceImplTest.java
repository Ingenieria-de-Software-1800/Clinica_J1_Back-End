package com.clinica.api;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException; // <-- NUEVO IMPORT
import org.springframework.security.crypto.password.PasswordEncoder;

import com.clinica.api.Config.JwtUtil;
import com.clinica.api.DTO.ModuloLogin.AuthResponseDTO;
import com.clinica.api.DTO.ModuloLogin.LoginDTO;
import com.clinica.api.Models.ModuloUsuarios.RolModel;
import com.clinica.api.Models.ModuloUsuarios.UsuarioModel;
import com.clinica.api.Repository.ModuloLogin.UsuarioRepository;
import com.clinica.api.Services.ModuloLogin.AuthServiceImpl;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtUtil jwtUtil;

    @InjectMocks
    private AuthServiceImpl authService;

    // ==========================================
    // TEST 1: Happy Path
    // ==========================================
    @Test
    void autenticar_CredencialesValidas_RetornaTokenExitosamente() {
        // Arrange
        LoginDTO loginDTO = new LoginDTO();
        loginDTO.setCorreoInstitucional("admin@unah.hn");
        loginDTO.setUsuarioPassword("1234");

        RolModel rol = new RolModel();
        rol.setNombrerol("ADMINISTRADOR");

        UsuarioModel usuarioMock = new UsuarioModel();
        usuarioMock.setIdusuario(UUID.randomUUID());
        usuarioMock.setCorreoInstitucional("admin@unah.hn");
        usuarioMock.setUsuariopassword("hashedPassword");
        usuarioMock.setRol(rol);
        usuarioMock.setActivo(true); // <-- CORRECCIÓN: Indispensable para que pase el filtro HU-36

        when(usuarioRepository.findByCorreoInstitucional("admin@unah.hn")).thenReturn(Optional.of(usuarioMock));
        when(passwordEncoder.matches("1234", "hashedPassword")).thenReturn(true);
        when(jwtUtil.generarToken(usuarioMock)).thenReturn("mocked.jwt.token.123");

        // Act
        AuthResponseDTO resultado = authService.autenticar(loginDTO);

        // Assert
        assertNotNull(resultado);
        assertEquals("mocked.jwt.token.123", resultado.getToken()); 
        assertEquals("Bearer", resultado.getTipo());
        assertEquals("admin@unah.hn", resultado.getCorreoInstitucional());
        assertEquals("ADMINISTRADOR", resultado.getRol());
        
        verify(jwtUtil, times(1)).generarToken(usuarioMock);
    }

    // ==========================================
    // TEST 2: Correo Inexistente
    // ==========================================
    @Test
    void autenticar_CorreoNoExiste_LanzaBadCredentialsException() {
        // Arrange
        LoginDTO loginDTO = new LoginDTO();
        loginDTO.setCorreoInstitucional("noexiste@unah.hn");
        loginDTO.setUsuarioPassword("1234");

        when(usuarioRepository.findByCorreoInstitucional("noexiste@unah.hn")).thenReturn(Optional.empty());

        // Act & Assert
        BadCredentialsException excepcion = assertThrows(
            BadCredentialsException.class, 
            () -> authService.autenticar(loginDTO)
        );

        assertEquals("Credenciales inválidas: El correo o la contraseña no coinciden.", excepcion.getMessage());
        
        verify(passwordEncoder, never()).matches(anyString(), anyString());
        verify(jwtUtil, never()).generarToken(any());
    }

    // ==========================================
    // TEST 3: Password Equivocado
    // ==========================================
    @Test
    void autenticar_PasswordIncorrecto_LanzaBadCredentialsException() {
        // Arrange
        LoginDTO loginDTO = new LoginDTO();
        loginDTO.setCorreoInstitucional("admin@unah.hn");
        loginDTO.setUsuarioPassword("passwordEquivocado");

        UsuarioModel usuarioMock = new UsuarioModel();
        usuarioMock.setCorreoInstitucional("admin@unah.hn");
        usuarioMock.setUsuariopassword("hashedPassword");
        usuarioMock.setActivo(true); // <-- CORRECCIÓN: Para que llegue hasta la comprobación de password

        when(usuarioRepository.findByCorreoInstitucional("admin@unah.hn")).thenReturn(Optional.of(usuarioMock));
        when(passwordEncoder.matches("passwordEquivocado", "hashedPassword")).thenReturn(false);

        // Act & Assert
        BadCredentialsException excepcion = assertThrows(
            BadCredentialsException.class, 
            () -> authService.autenticar(loginDTO)
        );

        assertEquals("Credenciales inválidas: El correo o la contraseña no coinciden.", excepcion.getMessage());
        
        verify(jwtUtil, never()).generarToken(any());
    }

    // ==========================================
    // TEST 4: Cuenta Desactivada (HU-36)
    // ==========================================
    @Test
    void autenticar_UsuarioDesactivado_LanzaDisabledException() {
        // Arrange
        LoginDTO loginDTO = new LoginDTO();
        loginDTO.setCorreoInstitucional("inactivo@unah.hn");
        loginDTO.setUsuarioPassword("1234");

        UsuarioModel usuarioMock = new UsuarioModel();
        usuarioMock.setCorreoInstitucional("inactivo@unah.hn");
        usuarioMock.setActivo(false); // <-- LA PRUEBA CLAVE: Simulamos una cuenta dada de baja

        when(usuarioRepository.findByCorreoInstitucional("inactivo@unah.hn")).thenReturn(Optional.of(usuarioMock));

        // Act & Assert
        DisabledException excepcion = assertThrows(
            DisabledException.class, 
            () -> authService.autenticar(loginDTO)
        );

        assertEquals("Tu cuenta ha sido desactivada. Contacta a un administrador.", excepcion.getMessage());
        
        // Verificamos que se ahorren recursos: jamás intenta comparar la contraseña ni generar tokens
        verify(passwordEncoder, never()).matches(anyString(), anyString());
        verify(jwtUtil, never()).generarToken(any());
    }
}