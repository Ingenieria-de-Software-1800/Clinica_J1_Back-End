package com.clinica.api;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import com.clinica.api.Models.EmpleadoModel;
import com.clinica.api.Models.EspecialidadModel;
import com.clinica.api.Models.MedicoModel;
import com.clinica.api.Models.NotaPsicologicaModel;
import com.clinica.api.Models.UsuarioModel;
import com.clinica.api.Repository.EmpleadoRepository;
import com.clinica.api.Repository.MedicoRepository;
import com.clinica.api.Repository.NotaPsicologicaRepository;
import com.clinica.api.Repository.UsuarioRepository;
import com.clinica.api.Services.NotaPsicologicaServiceImpl;

@ExtendWith(MockitoExtension.class)
class NotaPsicologicaServiceImplTest {

    @Mock private NotaPsicologicaRepository notaRepository;
    @Mock private UsuarioRepository usuarioRepository;
    @Mock private EmpleadoRepository empleadoRepository;
    @Mock private MedicoRepository medicoRepository;

    @InjectMocks private NotaPsicologicaServiceImpl psicologiaService;

    @Test
    void consultarNotasSeguras_SiEsOdontologo_RetornaSoloCompartidas() {
        // Arrange
        UUID idExpediente = UUID.randomUUID();
        String correo = "doctor@clinica.hn";

        UsuarioModel usuario = new UsuarioModel();
        usuario.setIdusuario(UUID.randomUUID());
        when(usuarioRepository.findByCorreoInstitucional(correo)).thenReturn(Optional.of(usuario));

        EmpleadoModel empleado = new EmpleadoModel();
        empleado.setIdempleado(UUID.randomUUID());
        when(empleadoRepository.findByUsuario_Idusuario(usuario.getIdusuario())).thenReturn(Optional.of(empleado));

        // Configuramos la especialidad como NO psicológica
        EspecialidadModel especialidad = new EspecialidadModel();
        especialidad.setNombreespecialidad("Odontología");
        
        MedicoModel medico = new MedicoModel();
        medico.setIdmedico(UUID.randomUUID());
        medico.setEspecialidad(especialidad);
        when(medicoRepository.findByEmpleado_Usuario_Idusuario(empleado.getIdempleado())).thenReturn(Optional.of(medico));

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
}