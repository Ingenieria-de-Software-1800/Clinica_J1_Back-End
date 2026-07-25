package com.clinica.api.Services.ModuloReportes;


import java.util.List;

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

         // 1. Obtenemos los resultados crudos de la base de datos (sin PageRequest)
        List<Object[]> resultadosCrudos = consultaRepository
                .obtenerTopDiagnosticosPorSemestreRaw(anio, mesInicio, mesFin);

        // 2. Mapeamos manualmente la lista de arreglos (Object[]) hacia tu DTO
        List<DiagnosticoFrecuenteDTO> topDiagnosticos = resultadosCrudos.stream()
                .map(fila -> new DiagnosticoFrecuenteDTO(
                        (String) fila[0],              // categoria (ej. "Medicina General")
                        (String) fila[1],              // diagnostico (recortado por el Regex)
                        ((Number) fila[2]).longValue() // frecuencia (seguro para conversiones de BD)
                ))
                .toList();

        // 3. Empaquetamos la lista lista y limpia en tu DTO final usando el Builder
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