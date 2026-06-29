package com.clinica.api;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import com.clinica.api.DTO.AtencionMedicaDTO;
import com.clinica.api.Models.CitaModel;
import com.clinica.api.Models.ConsultaModel;
import com.clinica.api.Models.EstudiantesModel;
import com.clinica.api.Models.ExpedienteModel;
import com.clinica.api.Repository.CitaRepository;
import com.clinica.api.Repository.ConsultaRepository;
import com.clinica.api.Repository.ExpedienteRepository;
import com.clinica.api.Services.ConsultaServiceImpl;
import com.clinica.api.Services.EstudianteInformacionService;

@ExtendWith(MockitoExtension.class)
class ConsultaServiceImplTest {

    @Mock private ConsultaRepository consultaRepository;
    @Mock private ExpedienteRepository expedienteRepository;
    @Mock private CitaRepository citaRepository;
    @Mock private EstudianteInformacionService informacionService;

    @InjectMocks
    private ConsultaServiceImpl consultaService;

    @Test
    void registrarAtencionMedica_DatosCorrectos_GuardaConsultaYActualizaInformacion() {
        // Arrange
        AtencionMedicaDTO dto = new AtencionMedicaDTO();
        dto.setIdExpediente(UUID.randomUUID());
        dto.setIdCita(UUID.randomUUID()); 
        dto.setCampo("Medicina General");
        dto.setSintomas("Dolor de cabeza");
        dto.setDiagnostico("Migraña");
        dto.setTratamiento("Paracetamol");
        dto.setEstatura(new BigDecimal("1.75"));
        dto.setPeso(new BigDecimal("70.5"));
        dto.setDiabetes(false);
        dto.setDiasReposo(3);

        EstudiantesModel estudianteMock = new EstudiantesModel();
        estudianteMock.setIdestudiante(UUID.randomUUID());

        ExpedienteModel expedienteMock = new ExpedienteModel();
        expedienteMock.setEstudiante(estudianteMock);

        // Stubs con el tipo correcto
        lenient().when(expedienteRepository.findById(dto.getIdExpediente()))
                 .thenReturn(Optional.of(expedienteMock));
        lenient().when(citaRepository.findById(dto.getIdCita()))
                 .thenReturn(Optional.of(new CitaModel()));
        lenient().when(consultaRepository.existsByCita_Idcita(dto.getIdCita()))
                 .thenReturn(false);

        when(consultaRepository.save(any(ConsultaModel.class)))
                .thenAnswer(i -> i.getArguments()[0]);

        // Act
        ConsultaModel resultado = consultaService.registrarAtencionMedica(dto);

        // Assert
        assertNotNull(resultado);
        assertEquals(LocalDate.now(), resultado.getFecha());
        assertEquals(3, resultado.getDiasReposo(), "Debe asignar correctamente los días de reposo");

        verify(informacionService, times(1)).actualizarMetricas(estudianteMock, dto);
        verify(consultaRepository, times(1)).save(any(ConsultaModel.class));
    }

    @Test
    void registrarAtencionMedica_CitaYaConsultada_LanzaExcepcion() {
        AtencionMedicaDTO dto = new AtencionMedicaDTO();
        dto.setIdExpediente(UUID.randomUUID());
        dto.setIdCita(UUID.randomUUID()); 

        when(expedienteRepository.findById(dto.getIdExpediente()))
                .thenReturn(Optional.of(new ExpedienteModel()));
        when(citaRepository.findById(dto.getIdCita()))
                .thenReturn(Optional.of(new CitaModel()));
        when(consultaRepository.existsByCita_Idcita(dto.getIdCita()))
                .thenReturn(true);

        IllegalArgumentException excepcion = assertThrows(
                IllegalArgumentException.class,
                () -> consultaService.registrarAtencionMedica(dto)
        );

        assertEquals("Error: Ya existe una consulta médica registrada para esta cita.",
                     excepcion.getMessage());
        verify(consultaRepository, never()).save(any());
        verify(informacionService, never()).actualizarMetricas(any(), any());
    }

    @Test
    void registrarAtencionMedica_ExpedienteNoExiste_LanzaExcepcionYNoGuardaNada() {
        AtencionMedicaDTO dto = new AtencionMedicaDTO();
        dto.setIdExpediente(UUID.randomUUID());
        dto.setIdCita(UUID.randomUUID());
        when(expedienteRepository.findById(dto.getIdExpediente()))
                .thenReturn(Optional.empty());

        IllegalArgumentException excepcion = assertThrows(
                IllegalArgumentException.class,
                () -> consultaService.registrarAtencionMedica(dto)
        );

        // ✅ Mensaje exacto que lanza el servicio
        assertEquals("El expediente indicado no existe.",
                     excepcion.getMessage());

        verify(informacionService, never()).actualizarMetricas(any(), any());
        verify(consultaRepository, never()).save(any());
    }
}