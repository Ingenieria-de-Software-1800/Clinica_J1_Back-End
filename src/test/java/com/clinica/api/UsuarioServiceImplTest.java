package com.clinica.api;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.clinica.api.DTO.ModuloExpedientes.ExpedienteDTO;
import com.clinica.api.DTO.ModuloUsuarios.ActualizarContactoDTO;
import com.clinica.api.DTO.ModuloUsuarios.RegistroCompletoDTO;
import com.clinica.api.Exceptions.ResourceNotFoundException;
import com.clinica.api.Models.ModuloExpedientes.CentroModel;
import com.clinica.api.Models.ModuloExpedientes.EstudiantesModel;
import com.clinica.api.Models.ModuloUsuarios.PersonaModel;
import com.clinica.api.Models.ModuloUsuarios.RolModel;
import com.clinica.api.Models.ModuloUsuarios.UsuarioModel;
import com.clinica.api.Repository.ModuloExpedientes.CentroRepository;
import com.clinica.api.Repository.ModuloExpedientes.EstudianteRepository;
import com.clinica.api.Repository.ModuloLogin.RolRepository;
import com.clinica.api.Repository.ModuloLogin.UsuarioRepository;
import com.clinica.api.Repository.ModuloUsuarios.CargoRepository;
import com.clinica.api.Repository.ModuloUsuarios.EmpleadoRepository;
import com.clinica.api.Repository.ModuloUsuarios.PersonaRepository;
import com.clinica.api.Services.ModuloExpedientes.ExpedienteService;
import com.clinica.api.Services.ModuloMedicos.MedicoService;
import com.clinica.api.Services.ModuloUsuarios.UsuarioServiceImpl;

import jakarta.persistence.EntityNotFoundException;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceImplTest {

    @Mock private RolRepository rolRepository;
    @Mock private PersonaRepository personaRepository;
    @Mock private UsuarioRepository usuarioRepository;
    @Mock private CentroRepository centroRepository;
    @Mock private EstudianteRepository estudianteRepository;
    
    @Mock private CargoRepository cargoRepository;
    @Mock private EmpleadoRepository empleadoRepository;
    @Mock private PasswordEncoder passwordEncoder;
    
    @Mock private ExpedienteService expedienteService;
    @Mock private MedicoService medicoService;

    @InjectMocks 
    private UsuarioServiceImpl usuarioService;

    @Test
    void recepcionistaIntentaRegistrarDoctor_LanzaExcepcion() {
        UUID idRolDoctor = UUID.randomUUID();

        RegistroCompletoDTO dto = new RegistroCompletoDTO();
        dto.setIdRol(idRolDoctor); 
        
        RolModel rolDoctor = new RolModel();
        rolDoctor.setNombrerol("DOCTOR");
        
        when(rolRepository.findById(idRolDoctor)).thenReturn(Optional.of(rolDoctor));

        AccessDeniedException excepcion = assertThrows(
            AccessDeniedException.class, 
            () -> usuarioService.RegistrarPerfilCompleto(dto, "RECEPCIONISTA")
        );

        assertEquals("Operación denegada: El personal de recepción solo puede registrar Estudiantes.", excepcion.getMessage());
    }

    @Test
    void dniDuplicado_LanzaExcepcion() {
        UUID idRolEstudiante = UUID.randomUUID();

        RegistroCompletoDTO dto = new RegistroCompletoDTO();
        dto.setIdRol(idRolEstudiante);
        dto.setDni("0801199912345");
        
        RolModel rolEstudiante = new RolModel();
        rolEstudiante.setNombrerol("ESTUDIANTES");
        when(rolRepository.findById(idRolEstudiante)).thenReturn(Optional.of(rolEstudiante));

        when(personaRepository.findByDni("0801199912345")).thenReturn(Optional.of(new PersonaModel()));

        IllegalArgumentException excepcion = assertThrows(
            IllegalArgumentException.class, 
            () -> usuarioService.RegistrarPerfilCompleto(dto, "ADMINISTRADOR")
        );

        assertTrue(excepcion.getMessage().contains("Conflicto: Una persona ya se encuentra registrada"));
    }

    @Test
    void recepcionistaRegistraEstudiante_ProcesoExitoso() {
        UUID idRolEstudiante = UUID.randomUUID();
        UUID idCentro = UUID.randomUUID();

        // 1. Arrange
        RegistroCompletoDTO dto = new RegistroCompletoDTO();
        dto.setIdRol(idRolEstudiante);
        dto.setDni("0801200012345");
        dto.setCorreoInstitucional("estudiante@unah.hn");
        dto.setUsuarioPassword("1234");
        dto.setIdCentro(idCentro);
        dto.setNoCuenta("20231000000");
        dto.setCarrera("Ingeniería en Sistemas");
        dto.setIdTipoSangre(null); 
        
        RolModel rolEstudiante = new RolModel();
        rolEstudiante.setNombrerol("ESTUDIANTES");
        
        CentroModel centro = new CentroModel();
        centro.setIdcentro(idCentro);

        when(rolRepository.findById(idRolEstudiante)).thenReturn(Optional.of(rolEstudiante));
        when(personaRepository.findByDni(anyString())).thenReturn(Optional.empty());
        when(usuarioRepository.findByCorreoInstitucional(anyString())).thenReturn(Optional.empty());
        when(passwordEncoder.encode(anyString())).thenReturn("hashedPassword");
        
        when(personaRepository.save(any())).thenReturn(new PersonaModel());
        when(usuarioRepository.save(any())).thenAnswer(i -> i.getArguments()[0]);
        when(centroRepository.findById(idCentro)).thenReturn(Optional.of(centro));

        EstudiantesModel estudianteGuardado = new EstudiantesModel();
        estudianteGuardado.setIdestudiante(UUID.randomUUID());
        when(estudianteRepository.saveAndFlush(any())).thenReturn(estudianteGuardado);

        // 2. Act
        UsuarioModel resultado = usuarioService.RegistrarPerfilCompleto(dto, "RECEPCIONISTA");

        // 3. Assert
        assertNotNull(resultado);
        assertEquals("estudiante@unah.hn", resultado.getCorreoInstitucional());
        
        verify(estudianteRepository, times(1)).saveAndFlush(any(EstudiantesModel.class));
        
        verify(expedienteService, times(1)).registrarExpediente(any(ExpedienteDTO.class));
    }

    // ========================================================================
    // Tests para alternarEstadoCuenta
    // ========================================================================

    @Test
    void alternarEstadoCuenta_usuarioActivo_pasaAInactivo() {
        UUID idUsuario = UUID.randomUUID();
        UsuarioModel usuario = new UsuarioModel();
        usuario.setIdusuario(idUsuario);
        usuario.setActivo(true);

        when(usuarioRepository.findById(idUsuario)).thenReturn(Optional.of(usuario));
        when(usuarioRepository.save(usuario)).thenReturn(usuario);

        usuarioService.alternarEstadoCuenta(idUsuario);

        assertFalse(usuario.getActivo(), "El usuario debería quedar como inactivo");
        verify(usuarioRepository, times(1)).save(usuario);
    }

    @Test
    void alternarEstadoCuenta_usuarioInactivo_pasaAActivo() {
        UUID idUsuario = UUID.randomUUID();
        UsuarioModel usuario = new UsuarioModel();
        usuario.setIdusuario(idUsuario);
        usuario.setActivo(false);

        when(usuarioRepository.findById(idUsuario)).thenReturn(Optional.of(usuario));
        when(usuarioRepository.save(usuario)).thenReturn(usuario);

        usuarioService.alternarEstadoCuenta(idUsuario);

        assertTrue(usuario.getActivo(), "El usuario debería quedar como activo");
        verify(usuarioRepository, times(1)).save(usuario);
    }

    @Test
    void alternarEstadoCuenta_usuarioNoExistente_lanzaExcepcion() {
        UUID idUsuario = UUID.randomUUID();

        when(usuarioRepository.findById(idUsuario)).thenReturn(Optional.empty());

        EntityNotFoundException excepcion = assertThrows(
            EntityNotFoundException.class,
            () -> usuarioService.alternarEstadoCuenta(idUsuario)
        );

        assertEquals("El usuario especificado no existe.", excepcion.getMessage());
        verify(usuarioRepository, times(0)).save(any());
    }
    @Test
void actualizarContactoEstudiante_datosValidos_actualizaCorrectamente() {

    UUID idEstudiante = UUID.randomUUID();

    ActualizarContactoDTO dto = new ActualizarContactoDTO();
    dto.setTelefono("99998888");
    dto.setCorreoInstitucional("nuevo@unah.hn");

    PersonaModel persona = new PersonaModel();
    persona.setTelefono("88887777");

    UsuarioModel usuario = new UsuarioModel();
    usuario.setIdusuario(UUID.randomUUID());
    usuario.setCorreoInstitucional("viejo@unah.hn");

    EstudiantesModel estudiante = new EstudiantesModel();
    estudiante.setPersona(persona);
    estudiante.setUsuario(usuario);

    when(estudianteRepository.findById(idEstudiante))
            .thenReturn(Optional.of(estudiante));

    when(usuarioRepository.findByCorreoInstitucional("nuevo@unah.hn"))
            .thenReturn(Optional.empty());

    usuarioService.actualizarContactoEstudiante(idEstudiante, dto);

    assertEquals("99998888", persona.getTelefono());
    assertEquals("nuevo@unah.hn", usuario.getCorreoInstitucional());

    verify(personaRepository).save(persona);
    verify(usuarioRepository).save(usuario);
}
@Test
void actualizarContactoEstudiante_sinDatos_lanzaExcepcion() {

    UUID id = UUID.randomUUID();

    ActualizarContactoDTO dto = new ActualizarContactoDTO();

    IllegalArgumentException ex = assertThrows(
            IllegalArgumentException.class,
            () -> usuarioService.actualizarContactoEstudiante(id, dto)
    );

    assertEquals(
            "Debe proporcionar al menos el teléfono o el correo electrónico a actualizar.",
            ex.getMessage());

    verify(estudianteRepository, times(0)).findById(any());
}
@Test
void actualizarContactoEstudiante_estudianteNoExiste_lanzaExcepcion() {

    UUID id = UUID.randomUUID();

    ActualizarContactoDTO dto = new ActualizarContactoDTO();
    dto.setTelefono("99998888");

    when(estudianteRepository.findById(id))
            .thenReturn(Optional.empty());

    assertThrows(
            ResourceNotFoundException.class,
            () -> usuarioService.actualizarContactoEstudiante(id, dto)
    );

    verify(personaRepository, times(0)).save(any());
    verify(usuarioRepository, times(0)).save(any());
}
@Test
void actualizarContactoEstudiante_correoDuplicado_lanzaExcepcion() {

    UUID id = UUID.randomUUID();

    ActualizarContactoDTO dto = new ActualizarContactoDTO();
    dto.setCorreoInstitucional("duplicado@unah.hn");

    PersonaModel persona = new PersonaModel();

    UsuarioModel usuarioActual = new UsuarioModel();
    usuarioActual.setIdusuario(UUID.randomUUID());

    EstudiantesModel estudiante = new EstudiantesModel();
    estudiante.setPersona(persona);
    estudiante.setUsuario(usuarioActual);

    UsuarioModel otroUsuario = new UsuarioModel();
    otroUsuario.setIdusuario(UUID.randomUUID());

    when(estudianteRepository.findById(id))
            .thenReturn(Optional.of(estudiante));

    when(usuarioRepository.findByCorreoInstitucional("duplicado@unah.hn"))
            .thenReturn(Optional.of(otroUsuario));

    IllegalArgumentException ex = assertThrows(
            IllegalArgumentException.class,
            () -> usuarioService.actualizarContactoEstudiante(id, dto)
    );

    assertTrue(ex.getMessage().contains("Conflicto"));

    verify(usuarioRepository, times(0)).save(any());
}
@Test
void actualizarContactoEstudiante_soloTelefono_actualizaTelefono() {

    UUID id = UUID.randomUUID();

    ActualizarContactoDTO dto = new ActualizarContactoDTO();
    dto.setTelefono("99991111");

    PersonaModel persona = new PersonaModel();

    UsuarioModel usuario = new UsuarioModel();
    usuario.setIdusuario(UUID.randomUUID());

    EstudiantesModel estudiante = new EstudiantesModel();
    estudiante.setPersona(persona);
    estudiante.setUsuario(usuario);

    when(estudianteRepository.findById(id))
            .thenReturn(Optional.of(estudiante));

    usuarioService.actualizarContactoEstudiante(id, dto);

    assertEquals("99991111", persona.getTelefono());

    verify(personaRepository).save(persona);
    verify(usuarioRepository, never()).save(any());
}

}
