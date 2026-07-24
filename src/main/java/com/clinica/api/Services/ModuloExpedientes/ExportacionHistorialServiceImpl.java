package com.clinica.api.Services.ModuloExpedientes;

import java.io.ByteArrayInputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.clinica.api.DTO.ModuloReportes.HistorialClinicoExportDTO;
import com.clinica.api.Exceptions.ResourceNotFoundException;
import com.clinica.api.Models.ModuloExpedientes.EstudianteInformacionModel;
import com.clinica.api.Models.ModuloExpedientes.ExpedienteModel;
import com.clinica.api.Repository.ModuloExpedientes.ConsultaRepository;
import com.clinica.api.Repository.ModuloExpedientes.EstudianteInformacionRepository;
import com.clinica.api.Repository.ModuloExpedientes.ExpedienteRepository;
import com.clinica.api.Utils.PdfGeneratorUtils;

import lombok.RequiredArgsConstructor;


@Service
@RequiredArgsConstructor
public class ExportacionHistorialServiceImpl implements ExportacionHistorialService {

    private final ExpedienteRepository expedienteRepository;
    private final ConsultaRepository consultaRepository;
    private final EstudianteInformacionRepository informacionRepository;
    private final PdfGeneratorUtils pdfGenerator; // Dependemos de la interfaz (DIP)

    @Override
    @Transactional(readOnly = true)
    public ByteArrayInputStream exportarPdfPorEstudiante(UUID idEstudiante) {
        
        // 1. Obtener Expediente Base (Manejo tradicional porque devuelve ExpedienteModel directo)
        ExpedienteModel expediente = expedienteRepository.findByEstudiante_Idestudiante(idEstudiante);
        if (expediente == null) {
            throw new ResourceNotFoundException("Expediente clínico no encontrado para el estudiante indicado.");
        }

        // 2. Obtener Información Física (Usando la ventaja del Optional que ya tenías)
        // Extrae la entidad si existe, si no, asigna null de forma segura.
        EstudianteInformacionModel info = informacionRepository.findByEstudiante_Idestudiante(idEstudiante).orElse(null);

        // 3. Armar Datos del Paciente
        var persona = expediente.getEstudiante().getPersona();
        String nombreCompleto = persona.getPrimerNombre() + " " + persona.getPrimerApellido();
        String centro = expediente.getEstudiante().getCentro() != null ? expediente.getEstudiante().getCentro().getNombrecentro() : "No Asignado";

        // 4. Mapear Consultas (Aquí incluirías también los mapeos para Recetas y Notas llamando a sus repos)
        var consultasEntity = consultaRepository.findByExpediente_IdexpedienteOrderByFechaDesc(expediente.getIdexpediente());
        List<HistorialClinicoExportDTO.ConsultaExportDTO> consultasDTO = consultasEntity.stream().map(c -> 
            HistorialClinicoExportDTO.ConsultaExportDTO.builder()
                .fecha(c.getFecha().toString())
                .diagnostico(c.getDiagnostico())
                .diasReposo(c.getDiasReposo() != null ? c.getDiasReposo() : 0)
                .build()
        ).collect(Collectors.toList());

        // 5. Construir el DTO Maestro
        HistorialClinicoExportDTO dto = HistorialClinicoExportDTO.builder()
                .nombreCompleto(nombreCompleto)
                .numeroCuenta(expediente.getEstudiante().getNoCuenta())
                .centroUniversitario(centro)
                .fechaGeneracion(LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")))
                .alergias(expediente.getAlergias() != null ? expediente.getAlergias() : "Ninguna")
                .tipoSangre(expediente.getTipoSangre() != null ? expediente.getTipoSangre().getTipoSangre() : "Desconocido")
                .estatura(info != null && info.getEstatura() != null ? info.getEstatura().toString() : "0.0")
                .peso(info != null && info.getPeso() != null ? info.getPeso().toString() : "0.0")
                .consultas(consultasDTO)
                .recetas(Collections.emptyList()) // Aquí mapeas tus recetas reales
                .notasPsicologicas(Collections.emptyList()) // Aquí mapeas tus notas reales
                .build();

        // 6. Generar y retornar el PDF
        return pdfGenerator.generarHistorialClinicoPdf(dto);
    }
}