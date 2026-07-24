package com.clinica.api;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import com.clinica.api.DTO.ModuloExpedientes.NotaPsicologicaDTO;
import com.clinica.api.DTO.ModuloExpedientes.NotaPsicologicaResponseDTO;
import com.clinica.api.Models.ModuloCitas.CitaModel;
import com.clinica.api.Models.ModuloExpedientes.ExpedienteModel;
import com.clinica.api.Models.ModuloMedicos.MedicoModel;
import com.clinica.api.Models.ModuloMedicos.NotaPsicologicaModel;
import com.clinica.api.Models.ModuloUsuarios.EspecialidadModel;
import com.clinica.api.Models.ModuloUsuarios.UsuarioModel;
import com.clinica.api.Repository.ModuloCitas.CitaRepository;
import com.clinica.api.Repository.ModuloExpedientes.ExpedienteRepository;
import com.clinica.api.Repository.ModuloExpedientes.NotaPsicologicaRepository;
import com.clinica.api.Repository.ModuloLogin.UsuarioRepository;
import com.clinica.api.Repository.ModuloMedicos.MedicoRepository;
import com.clinica.api.Repository.ModuloUsuarios.EmpleadoRepository;
import com.clinica.api.Services.ModuloMedicos.NotaPsicologicaServiceImpl;

@ExtendWith(MockitoExtension.class)
class NotaPsicologicaServiceImplTest {

    @Mock private NotaPsicologicaRepository notaRepository;
    @Mock private UsuarioRepository usuarioRepository;
    @Mock private MedicoRepository medicoRepository;
    
    @Mock private EmpleadoRepository empleadoRepository; 
    
    @Mock private CitaRepository citaRepository;
    @Mock private ExpedienteRepository expedienteRepository;

    @InjectMocks private NotaPsicologicaServiceImpl psicologiaService;

    @Test
    void consultarNotasSeguras_SiEsOdontologo_RetornaSoloCompartidas() {
        // Arrange
        UUID idExpediente = UUID.randomUUID();
        String correo = "doctor@clinica.hn";

        UsuarioModel usuario = new UsuarioModel();
        usuario.setIdusuario(UUID.randomUUID());
        
        when(usuarioRepository.findByCorreoInstitucional(correo)).thenReturn(Optional.of(usuario));

        // NOTA: Se eliminó el mock de empleadoRepository porque la refactorización 
        // del servicio ya no lo utiliza, evitando el error de UnnecessaryStubbingException.

        EspecialidadModel especialidad = new EspecialidadModel();
        especialidad.setNombreespecialidad("Odontología");
        
        MedicoModel medico = new MedicoModel();
        medico.setIdmedico(UUID.randomUUID());
        medico.setEspecialidad(especialidad);
        
        when(medicoRepository.findByEmpleado_Usuario_Idusuario(usuario.getIdusuario())).thenReturn(Optional.of(medico));

        NotaPsicologicaModel notaCompartida = new NotaPsicologicaModel();
        notaCompartida.setIdNota(UUID.randomUUID());
        notaCompartida.setContenido("Paciente con bruxismo por estrés.");
        // No le asignamos psicólogo autor para probar la regla de "Psicólogo No Registrado"
        
        when(notaRepository.findByExpediente_IdexpedienteAndNotasCompartidas_MedicoDestino_IdmedicoOrderByFechaDesc(idExpediente, medico.getIdmedico()))
            .thenReturn(List.of(notaCompartida));

        // Act
        // CAMBIO: Ahora recibe una lista de NotaPsicologicaResponseDTO
        List<NotaPsicologicaResponseDTO> resultado = psicologiaService.consultarNotasSeguras(idExpediente, correo);

        // Assert
        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        
        // Verificamos que el mapeo al DTO haya funcionado correctamente
        assertEquals("Paciente con bruxismo por estrés.", resultado.get(0).getContenido());
        assertEquals("Psicólogo No Registrado", resultado.get(0).getNombrePsicologo());
        
        verify(notaRepository, never()).findByExpediente_IdexpedienteOrderByFechaDesc(any());
        verify(notaRepository, times(1)).findByExpediente_IdexpedienteAndNotasCompartidas_MedicoDestino_IdmedicoOrderByFechaDesc(idExpediente, medico.getIdmedico());
    }

    // ==========================================
    // TESTS PARA LA CREACIÓN DE NOTAS
    // ==========================================

    @Test
    void registrarNota_DatosCorrectos_GuardaLaNotaConFechaYCita() {
        // Arrange
        String correoOperador = "psicologo@clinica.hn";
        
        NotaPsicologicaDTO dto = new NotaPsicologicaDTO();
        dto.setIdCita(UUID.randomUUID());
        dto.setIdExpediente(UUID.randomUUID());
        dto.setContenido("Paciente muestra avances en el manejo del estrés.");

        CitaModel citaMock = new CitaModel();
        ExpedienteModel expedienteMock = new ExpedienteModel();
        
        UsuarioModel usuarioMock = new UsuarioModel();
        usuarioMock.setIdusuario(UUID.randomUUID());
        
        MedicoModel psicologoMock = new MedicoModel();
        psicologoMock.setIdmedico(UUID.randomUUID());

        when(citaRepository.findById(dto.getIdCita())).thenReturn(Optional.of(citaMock));
        when(expedienteRepository.findById(dto.getIdExpediente())).thenReturn(Optional.of(expedienteMock));
        
        when(usuarioRepository.findByCorreoInstitucional(correoOperador)).thenReturn(Optional.of(usuarioMock));
        when(medicoRepository.findByEmpleado_Usuario_Idusuario(usuarioMock.getIdusuario())).thenReturn(Optional.of(psicologoMock));

        // Act
        psicologiaService.registrarNota(dto, correoOperador);

        // Assert
        ArgumentCaptor<NotaPsicologicaModel> captor = ArgumentCaptor.forClass(NotaPsicologicaModel.class);
        verify(notaRepository, times(1)).save(captor.capture());
        
        NotaPsicologicaModel notaGuardada = captor.getValue();
        
        assertNotNull(notaGuardada);
        assertEquals(citaMock, notaGuardada.getCita(), "La cita debe estar vinculada correctamente");
        assertEquals(expedienteMock, notaGuardada.getExpediente(), "El expediente debe estar vinculado correctamente");
        assertEquals("Paciente muestra avances en el manejo del estrés.", notaGuardada.getContenido());
        assertNotNull(notaGuardada.getFecha(), "El LocalDateTime debió asignarse automáticamente");
    }

    @Test
    void registrarNota_CitaNoExiste_LanzaExcepcion() {
        // Arrange
        String correoOperador = "psicologo@clinica.hn";
        NotaPsicologicaDTO dto = new NotaPsicologicaDTO();
        dto.setIdCita(UUID.randomUUID());

        when(citaRepository.findById(dto.getIdCita())).thenReturn(Optional.empty());

        // Act & Assert
        IllegalArgumentException excepcion = assertThrows(
            IllegalArgumentException.class, 
            () -> psicologiaService.registrarNota(dto, correoOperador)
        );

        assertEquals("La cita médica indicada no existe.", excepcion.getMessage());
        
        verify(notaRepository, never()).save(any());
    }
}