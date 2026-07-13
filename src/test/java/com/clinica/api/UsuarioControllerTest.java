package com.clinica.api;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import com.clinica.api.Controller.ModuloUsuarios.UsuarioController;
import com.clinica.api.DTO.ModuloUsuarios.ActualizarContactoDTO;
import com.clinica.api.DTO.ModuloUsuarios.RegistroCompletoDTO;
import com.clinica.api.Models.ModuloUsuarios.UsuarioModel;
import com.clinica.api.Services.ModuloUsuarios.UsuarioService;


@ExtendWith(MockitoExtension.class)
class UsuarioControllerTest {

    @Mock
    private UsuarioService usuarioService;

    @InjectMocks
    private UsuarioController usuarioController;

    @Test
    void registroSinToken_DisparaEscudoDefensivo() {
        RegistroCompletoDTO dto = new RegistroCompletoDTO();

        // Enviamos auth como NULL
        AccessDeniedException excepcion = assertThrows(
            AccessDeniedException.class, 
            () -> usuarioController.registrarUsuarioCompleto(dto, null)
        );

        assertEquals("Acceso denegado: No enviaste el token.", excepcion.getMessage());
    }

    @Test
    void registroConTokenValido_RetornaStatus201() {
        RegistroCompletoDTO dto = new RegistroCompletoDTO();
        
        // Simulamos la autenticación de Spring Security
        Authentication authMock = mock(Authentication.class);
        when(authMock.isAuthenticated()).thenReturn(true);
        
        // Simulamos la extracción del rol RECEPCIONISTA
        Collection<? extends GrantedAuthority> authorities = List.of(new SimpleGrantedAuthority("RECEPCIONISTA"));
        doReturn(authorities).when(authMock).getAuthorities();

        UsuarioModel usuarioCreado = new UsuarioModel();
        usuarioCreado.setCorreoInstitucional("nuevo@unah.hn");

        when(usuarioService.RegistrarPerfilCompleto(any(RegistroCompletoDTO.class), eq("RECEPCIONISTA")))
            .thenReturn(usuarioCreado);

        // Ejecutamos
        ResponseEntity<UsuarioModel> response = usuarioController.registrarUsuarioCompleto(dto, authMock);

        // Verificamos el código HTTP y el cuerpo
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("nuevo@unah.hn", response.getBody().getCorreoInstitucional());
    }
    @Test
void actualizarContactoEstudiante() {

    UUID id = UUID.randomUUID();

    ActualizarContactoDTO dto = new ActualizarContactoDTO();
    dto.setTelefono("99998888");

    ResponseEntity<String> response =
            usuarioController.actualizarContactoEstudiante(id, dto);

    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertEquals(
            "Datos de contacto actualizados exitosamente",
            response.getBody());

    verify(usuarioService).actualizarContactoEstudiante(id, dto);
}
}