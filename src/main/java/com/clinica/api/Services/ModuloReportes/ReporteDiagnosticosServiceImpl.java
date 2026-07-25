package com.clinica.api.Services.ModuloReportes;


import java.util.List;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.clinica.api.DTO.ModuloReportes.DiagnosticoFrecuenteDTO;
import com.clinica.api.DTO.ModuloReportes.ReporteTopDiagnosticosDTO;
import com.clinica.api.Repository.ModuloExpedientes.ConsultaRepository;
import com.clinica.api.Utils.PdfTopDiagnosticosGenerator;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ReporteDiagnosticosServiceImpl implements ReporteDiagnosticosService {

    private final ConsultaRepository consultaRepository;
    private final PdfTopDiagnosticosGenerator pdfGenerator;

    @Override
    @Transactional(readOnly = true)
    public ReporteTopDiagnosticosDTO obtenerTopDiagnosticosPorSemestre(int semestre, int anio) { // <-- CORRECCIÓN AQUÍ
        
        // Validación de reglas de negocio
        if (semestre < 1 || semestre > 2) {
            throw new IllegalArgumentException("El semestre debe ser 1 o 2.");
        }

        // Lógica de cálculo de meses
        int mesInicio = (semestre == 1) ? 1 : 7;
        int mesFin = (semestre == 1) ? 6 : 12;

        // Paginación para obtener solo los primeros 10 (LIMIT 10 equivalente en JPA)
        List<DiagnosticoFrecuenteDTO> topDiagnosticos = consultaRepository
                .obtenerTopDiagnosticosPorSemestre(anio, mesInicio, mesFin, PageRequest.of(0, 10));

        return ReporteTopDiagnosticosDTO.builder()
                .semestre(semestre)
                .anio(anio)
                .diagnosticos(topDiagnosticos)
                .build();
    }

    @Override // <-- Es buena práctica agregar el Override aquí también
    @Transactional(readOnly = true)
    public byte[] exportarTopDiagnosticosPdf(int semestre, int anio) {
        // Reutilizamos la lógica de obtención (Alta Cohesión)
        ReporteTopDiagnosticosDTO datos = obtenerTopDiagnosticosPorSemestre(semestre, anio);
        
        // Delegamos el dibujo al componente PDF (Bajo Acoplamiento)
        return pdfGenerator.generarReportePdf(datos);
    }
}