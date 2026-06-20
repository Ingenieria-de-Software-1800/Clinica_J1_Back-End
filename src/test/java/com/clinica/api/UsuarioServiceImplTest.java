package com.clinica.api;

//PRUEBAS UNITARIAS
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.clinica.api.DTO.RegistroCompletoDTO;
import com.clinica.api.Models.CentroModel;
import com.clinica.api.Models.PersonaModel;
import com.clinica.api.Models.RolModel;
import com.clinica.api.Models.UsuarioModel;
import com.clinica.api.Repository.CentroRepository;
import com.clinica.api.Repository.EstudianteRepository;
import com.clinica.api.Repository.PersonaRepository;
import com.clinica.api.Repository.RolRepository;
import com.clinica.api.Repository.UsuarioRepository;
import com.clinica.api.Services.UsuarioServiceImpl;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceImplTest {

    @Mock private RolRepository rolRepository;
    @Mock private PersonaRepository personaRepository;
    @Mock private UsuarioRepository usuarioRepository;
    @Mock private CentroRepository centroRepository;
    @Mock private EstudianteRepository estudianteRepository;
    @Mock private PasswordEncoder passwordEncoder;

    @InjectMocks 
    private UsuarioServiceImpl usuarioService;

    @Test
    void recepcionistaIntentaRegistrarDoctor_LanzaExcepcion() {
        // Generamos un UUID falso para la prueba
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

        // Simulamos que la base de datos ya encontró a alguien con ese DNI
        when(personaRepository.findByDni("0801199912345")).thenReturn(Optional.of(new PersonaModel()));

        IllegalArgumentException excepcion = assertThrows(
            IllegalArgumentException.class, 
            () -> usuarioService.RegistrarPerfilCompleto(dto, "ADMINISTRADOR")
        );

        assertTrue(excepcion.getMessage().contains("Conflicto: Una persona ya se encuentra registrada"));
    }

    @Test
    void recepcionistaRegistraEstudiante_ProcesoExitoso() {
        // Generamos UUIDs falsos
        UUID idRolEstudiante = UUID.randomUUID();
        UUID idCentro = UUID.randomUUID();

        // 1. Arrange: Preparamos los datos
        RegistroCompletoDTO dto = new RegistroCompletoDTO();
        dto.setIdRol(idRolEstudiante);
        dto.setDni("0801200012345");
        dto.setCorreoInstitucional("estudiante@unah.hn");
        dto.setUsuarioPassword("1234");
        dto.setIdCentro(idCentro);
        dto.setNoCuenta("20231000000");
        dto.setCarrera("Ingeniería en Sistemas");
        
        RolModel rolEstudiante = new RolModel();
        rolEstudiante.setNombrerol("ESTUDIANTES");
        
        CentroModel centro = new CentroModel();
        centro.setIdcentro(idCentro);

        // Entrenamos los mocks
        when(rolRepository.findById(idRolEstudiante)).thenReturn(Optional.of(rolEstudiante));
        when(personaRepository.findByDni(anyString())).thenReturn(Optional.empty());
        when(usuarioRepository.findByCorreoInstitucional(anyString())).thenReturn(Optional.empty());
        when(passwordEncoder.encode(anyString())).thenReturn("hashedPassword");
        
        when(personaRepository.save(any())).thenReturn(new PersonaModel());
        when(usuarioRepository.save(any())).thenAnswer(i -> i.getArguments()[0]);
        when(centroRepository.findById(idCentro)).thenReturn(Optional.of(centro));

        // 2. Act: Ejecutamos el método
        UsuarioModel resultado = usuarioService.RegistrarPerfilCompleto(dto, "RECEPCIONISTA");

        // 3. Assert: Verificamos
        assertNotNull(resultado);
        assertEquals("estudiante@unah.hn", resultado.getCorreoInstitucional());
        
        // Verificamos que se haya llamado al repositorio de estudiantes
        verify(estudianteRepository, times(1)).save(any());
    }
}