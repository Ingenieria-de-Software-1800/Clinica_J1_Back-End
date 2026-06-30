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

import com.clinica.api.DTO.NotaPsicologicaDTO;
import com.clinica.api.Models.CitaModel;
import com.clinica.api.Models.EspecialidadModel;
import com.clinica.api.Models.ExpedienteModel;
import com.clinica.api.Models.MedicoModel;
import com.clinica.api.Models.NotaPsicologicaModel;
import com.clinica.api.Models.UsuarioModel;
import com.clinica.api.Repository.CitaRepository;
import com.clinica.api.Repository.ExpedienteRepository;
import com.clinica.api.Repository.MedicoRepository;
import com.clinica.api.Repository.NotaPsicologicaRepository;
import com.clinica.api.Repository.UsuarioRepository;
import com.clinica.api.Services.NotaPsicologicaServiceImpl;

@ExtendWith(MockitoExtension.class)
class NotaPsicologicaServiceImplTest {

    @Mock private NotaPsicologicaRepository notaRepository; // Asumiendo que así lo llamas en el Service
    @Mock private UsuarioRepository usuarioRepository;
    @Mock private MedicoRepository medicoRepository;
    
    // Nuevos mocks necesarios para registrar la nota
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
        
        // Verifica si en tu servicio usas findByCorreo o findByCorreoInstitucional y ajusta aquí si es necesario
        when(usuarioRepository.findByCorreoInstitucional(correo)).thenReturn(Optional.of(usuario));

        // Configuramos la especialidad como NO psicológica
        EspecialidadModel especialidad = new EspecialidadModel();
        especialidad.setNombreespecialidad("Odontología");
        
        MedicoModel medico = new MedicoModel();
        medico.setIdmedico(UUID.randomUUID());
        medico.setEspecialidad(especialidad);
        
        // Ajustado a la nueva refactorización (Navegación directa, sin mockear Empleado)
        when(medicoRepository.findByEmpleado_Usuario_Idusuario(usuario.getIdusuario())).thenReturn(Optional.of(medico));

        NotaPsicologicaModel notaCompartida = new NotaPsicologicaModel();
        when(notaRepository.findByExpediente_IdexpedienteAndNotasCompartidas_MedicoDestino_IdmedicoOrderByFechaDesc(idExpediente, medico.getIdmedico()))
            .thenReturn(List.of(notaCompartida));

        // Act
        List<NotaPsicologicaModel> resultado = psicologiaService.consultarNotasSeguras(idExpediente, correo);

        // Assert
        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        verify(notaRepository, never()).findByExpediente_IdexpedienteOrderByFechaDesc(any());
        verify(notaRepository, times(1)).findByExpediente_IdexpedienteAndNotasCompartidas_MedicoDestino_IdmedicoOrderByFechaDesc(idExpediente, medico.getIdmedico());
    }

    // ==========================================
    // NUEVOS TESTS PARA LA CREACIÓN DE NOTAS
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
        
        // Asumiendo que el método usado en registrarNota es findByCorreo. 
        // Si tu servicio usa findByCorreoInstitucional, cámbialo en la siguiente línea.
        when(usuarioRepository.findByCorreoInstitucional(correoOperador)).thenReturn(Optional.of(usuarioMock));
        when(medicoRepository.findByEmpleado_Usuario_Idusuario(usuarioMock.getIdusuario())).thenReturn(Optional.of(psicologoMock));

        // Act
        psicologiaService.registrarNota(dto, correoOperador);

        // Assert
        // Capturamos el objeto exacto que se intentó guardar en la base de datos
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
        
        // Verifica que se abortó la operación (Fail-Fast)
        verify(notaRepository, never()).save(any());
    }
}