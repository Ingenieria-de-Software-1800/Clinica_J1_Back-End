package com.clinica.api;

import java.io.ByteArrayInputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import com.clinica.api.DTO.ModuloReportes.HistorialClinicoExportDTO;
import com.clinica.api.Exceptions.ResourceNotFoundException;
import com.clinica.api.Models.ModuloExpedientes.ConsultaModel;
import com.clinica.api.Models.ModuloExpedientes.EstudianteInformacionModel;
import com.clinica.api.Models.ModuloExpedientes.ExpedienteModel;
import com.clinica.api.Repository.ModuloExpedientes.ConsultaRepository;
import com.clinica.api.Repository.ModuloExpedientes.EstudianteInformacionRepository;
import com.clinica.api.Repository.ModuloExpedientes.ExpedienteRepository;
import com.clinica.api.Services.ModuloExpedientes.ExportacionHistorialServiceImpl;
import com.clinica.api.Utils.PdfGeneratorUtils;

@ExtendWith(MockitoExtension.class)
public class ExportacionHistorialServiceImplTest {

    @Mock
    private ExpedienteRepository expedienteRepository;

    @Mock
    private ConsultaRepository consultaRepository;

    @Mock
    private EstudianteInformacionRepository informacionRepository;

    @Mock
    private PdfGeneratorUtils pdfGenerator;

    @InjectMocks
    private ExportacionHistorialServiceImpl exportacionService;

    @Test
    @DisplayName("Debe lanzar excepción si el estudiante no tiene expediente clínico")
    void exportarPdf_SinExpediente_LanzaExcepcion() {
        // 1. Arrange
        UUID idEstudiante = UUID.randomUUID();
        when(expedienteRepository.findByEstudiante_Idestudiante(idEstudiante)).thenReturn(null);

        // 2 & 3. Act & Assert
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> {
            exportacionService.exportarPdfPorEstudiante(idEstudiante);
        });

        assertEquals("Expediente clínico no encontrado para el estudiante indicado.", exception.getMessage());
        verify(pdfGenerator, never()).generarHistorialClinicoPdf(any());
    }

    @Test
    @DisplayName("HU-34: Debe mapear correctamente el DTO con datos completos y llamar al generador PDF")
    void exportarPdf_ConDatosCompletos_MapeaGeneraCorrectamente() {
        // 1. Arrange
        UUID idEstudiante = UUID.randomUUID();
        UUID idExpediente = UUID.randomUUID();

        // Usamos RETURNS_DEEP_STUBS para simular fácilmente las relaciones anidadas sin instanciar 10 clases
        ExpedienteModel mockExpediente = mock(ExpedienteModel.class, RETURNS_DEEP_STUBS);
        when(mockExpediente.getIdexpediente()).thenReturn(idExpediente);
        when(mockExpediente.getEstudiante().getPersona().getPrimerNombre()).thenReturn("Carlos");
        when(mockExpediente.getEstudiante().getPersona().getPrimerApellido()).thenReturn("Mendoza");
        when(mockExpediente.getEstudiante().getNoCuenta()).thenReturn("20201001234");
        when(mockExpediente.getEstudiante().getCentro().getNombrecentro()).thenReturn("Ciudad Universitaria");
        when(mockExpediente.getAlergias()).thenReturn("Penicilina");
        when(mockExpediente.getTipoSangre().getTipoSangre()).thenReturn("O+");

        EstudianteInformacionModel mockInfo = mock(EstudianteInformacionModel.class);
        when(mockInfo.getEstatura()).thenReturn(new BigDecimal(1.75));
        when(mockInfo.getPeso()).thenReturn(new BigDecimal(70.5));

        ConsultaModel mockConsulta = mock(ConsultaModel.class);
        when(mockConsulta.getFecha()).thenReturn(LocalDate.now());
        when(mockConsulta.getDiagnostico()).thenReturn("Faringitis");
        when(mockConsulta.getDiasReposo()).thenReturn(3);

        when(expedienteRepository.findByEstudiante_Idestudiante(idEstudiante)).thenReturn(mockExpediente);
        when(informacionRepository.findByEstudiante_Idestudiante(idEstudiante)).thenReturn(Optional.of(mockInfo));
        when(consultaRepository.findByExpediente_IdexpedienteOrderByFechaDesc(idExpediente)).thenReturn(List.of(mockConsulta));
        
        ByteArrayInputStream mockPdfStream = new ByteArrayInputStream(new byte[0]);
        when(pdfGenerator.generarHistorialClinicoPdf(any(HistorialClinicoExportDTO.class))).thenReturn(mockPdfStream);

        // 2. Act
        ByteArrayInputStream resultado = exportacionService.exportarPdfPorEstudiante(idEstudiante);

        // 3. Assert
        assertNotNull(resultado);

        // Verificamos usando ArgumentCaptor para interceptar el DTO justo antes de que se envíe al PDF
        ArgumentCaptor<HistorialClinicoExportDTO> dtoCaptor = ArgumentCaptor.forClass(HistorialClinicoExportDTO.class);
        verify(pdfGenerator, times(1)).generarHistorialClinicoPdf(dtoCaptor.capture());

        HistorialClinicoExportDTO dtoCapturado = dtoCaptor.getValue();
        
        // Comprobamos la integridad del mapeo
        assertEquals("Carlos Mendoza", dtoCapturado.getNombreCompleto());
        assertEquals("20201001234", dtoCapturado.getNumeroCuenta());
        assertEquals("Ciudad Universitaria", dtoCapturado.getCentroUniversitario());
        assertEquals("Penicilina", dtoCapturado.getAlergias());
        assertEquals("1.75", dtoCapturado.getEstatura());
        assertEquals(1, dtoCapturado.getConsultas().size());
        assertEquals("Faringitis", dtoCapturado.getConsultas().get(0).getDiagnostico());
    }

    @Test
    @DisplayName("HU-34 Criterio 2: Manejo seguro de nulos (Sin registros) para campos opcionales")
    void exportarPdf_SinDatosOpcionales_AsignaValoresPorDefecto() {
        // 1. Arrange
        UUID idEstudiante = UUID.randomUUID();
        UUID idExpediente = UUID.randomUUID();

        // Expediente muy básico sin relaciones opcionales
        ExpedienteModel mockExpediente = mock(ExpedienteModel.class, RETURNS_DEEP_STUBS);
        when(mockExpediente.getIdexpediente()).thenReturn(idExpediente);
        when(mockExpediente.getEstudiante().getPersona().getPrimerNombre()).thenReturn("Ana");
        when(mockExpediente.getEstudiante().getPersona().getPrimerApellido()).thenReturn("");
        when(mockExpediente.getEstudiante().getNoCuenta()).thenReturn("20211005678");
        // Forzamos nulos
        when(mockExpediente.getEstudiante().getCentro()).thenReturn(null);
        when(mockExpediente.getAlergias()).thenReturn(null);
        when(mockExpediente.getTipoSangre()).thenReturn(null);

        when(expedienteRepository.findByEstudiante_Idestudiante(idEstudiante)).thenReturn(mockExpediente);
        // Simulamos que no hay métricas físicas (Optional.empty)
        when(informacionRepository.findByEstudiante_Idestudiante(idEstudiante)).thenReturn(Optional.empty());
        // Simulamos que no hay consultas
        when(consultaRepository.findByExpediente_IdexpedienteOrderByFechaDesc(idExpediente)).thenReturn(Collections.emptyList());

        when(pdfGenerator.generarHistorialClinicoPdf(any())).thenReturn(new ByteArrayInputStream(new byte[0]));

        // 2. Act
        exportacionService.exportarPdfPorEstudiante(idEstudiante);

        // 3. Assert
        ArgumentCaptor<HistorialClinicoExportDTO> dtoCaptor = ArgumentCaptor.forClass(HistorialClinicoExportDTO.class);
        verify(pdfGenerator).generarHistorialClinicoPdf(dtoCaptor.capture());

        HistorialClinicoExportDTO dtoCapturado = dtoCaptor.getValue();

        // Comprobamos que el servicio inyectó los valores por defecto (Defensive Programming)
        assertEquals("No Asignado", dtoCapturado.getCentroUniversitario());
        assertEquals("Ninguna", dtoCapturado.getAlergias());
        assertEquals("Desconocido", dtoCapturado.getTipoSangre());
        assertEquals("0.0", dtoCapturado.getEstatura());
        assertEquals("0.0", dtoCapturado.getPeso());
        assertTrue(dtoCapturado.getConsultas().isEmpty());
    }
}