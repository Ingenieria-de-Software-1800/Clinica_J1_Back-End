package com.clinica.api;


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
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import com.clinica.api.DTO.AtencionMedicaDTO;
import com.clinica.api.Models.CitaModel;
import com.clinica.api.Models.ConsultaModel;
import com.clinica.api.Models.ExpedienteModel;
import com.clinica.api.Repository.CitaRepository;
import com.clinica.api.Repository.ConsultaRepository;
import com.clinica.api.Repository.ExpedienteRepository;
import com.clinica.api.Services.ConsultaServiceImpl;

@ExtendWith(MockitoExtension.class)
class ConsultaServiceImplTest {

    @Mock private ConsultaRepository consultaRepository;
    @Mock private ExpedienteRepository expedienteRepository;
    @Mock private CitaRepository citaRepository;

    @InjectMocks 
    private ConsultaServiceImpl consultaService;

    @Test
    void registrarAtencionMedica_DatosCorrectos_GuardaYGeneraNotaClinica() {
        // Arrange
        AtencionMedicaDTO dto = new AtencionMedicaDTO();
        dto.setIdExpediente(UUID.randomUUID());
        dto.setIdCita(UUID.randomUUID());
        dto.setCampo("Medicina General");
        dto.setSintomas("Dolor de cabeza y fiebre");
        dto.setDiagnostico("Migraña aguda");
        dto.setTratamiento("Paracetamol y reposo en cuarto oscuro");

        when(expedienteRepository.findById(dto.getIdExpediente())).thenReturn(Optional.of(new ExpedienteModel()));
        when(citaRepository.findById(dto.getIdCita())).thenReturn(Optional.of(new CitaModel()));
        
        when(consultaRepository.save(any(ConsultaModel.class))).thenAnswer(i -> i.getArguments()[0]);

        // Act
        ConsultaModel resultado = consultaService.registrarAtencionMedica(dto);

        // Assert (Validando Criterios de Aceptación)
        assertNotNull(resultado);
        assertEquals(LocalDate.now(), resultado.getFecha(), "La fecha debe registrarse automáticamente a la fecha actual");
        
        // Verificamos que la nota clínica se armó correctamente
        String notaEsperada = "SÍNTOMAS: Dolor de cabeza y fiebre \nDIAGNÓSTICO: Migraña aguda \nTRATAMIENTO: Paracetamol y reposo en cuarto oscuro";
        assertEquals(notaEsperada, resultado.getDiagnostico());
        
        verify(consultaRepository, times(1)).save(any(ConsultaModel.class));
    }

    @Test
    void registrarAtencionMedica_ExpedienteNoExiste_LanzaExcepcion() {
        // Arrange
        AtencionMedicaDTO dto = new AtencionMedicaDTO();
        dto.setIdExpediente(UUID.randomUUID());
        dto.setIdCita(UUID.randomUUID());

        when(expedienteRepository.findById(dto.getIdExpediente())).thenReturn(Optional.empty());

        // Act & Assert
        IllegalArgumentException excepcion = assertThrows(
            IllegalArgumentException.class, 
            () -> consultaService.registrarAtencionMedica(dto)
        );

        assertEquals("El expediente indicado no existe en el sistema.", excepcion.getMessage());
        verify(consultaRepository, never()).save(any());
    }
}