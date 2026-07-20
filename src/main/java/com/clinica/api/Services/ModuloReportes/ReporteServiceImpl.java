package com.clinica.api.Services.ModuloReportes;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.clinica.api.DTO.ModuloReportes.ReporteAreaDTO;
import com.clinica.api.DTO.ModuloReportes.ReporteMensualResponseDTO;
import com.clinica.api.Repository.ModuloExpedientes.ConsultaRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ReporteServiceImpl implements ReporteService{

    private final ConsultaRepository consultaRepository;

    @Override
    @Transactional
    public ReporteMensualResponseDTO generarReporteMensual(int mes, int anio) {
        
        // 1. Inicializar el mapa garantizando los ceros
        Map<String, Long> estadisticas = new LinkedHashMap<>();
        estadisticas.put("Médica (General)", 0L);
        estadisticas.put("Odontológica", 0L);
        estadisticas.put("Psicológica", 0L);

        // 2. Obtener TODAS las consultas agrupadas en un solo viaje a la BD
        List<Object[]> consultasDB = consultaRepository.contarConsultasPorCampoYMes(mes, anio);
        
        // 3. Mapear los resultados
        for (Object[] fila : consultasDB) {
            String campo = fila[0] != null ? fila[0].toString().toLowerCase() : "";
            Long cantidad = (Long) fila[1];

            if (campo.contains("general")) {
                estadisticas.put("Médica (General)", estadisticas.get("Médica (General)") + cantidad);
            } else if (campo.contains("odontolog")) {
                estadisticas.put("Odontológica", estadisticas.get("Odontológica") + cantidad);
            } else if (campo.contains("psicolog")) {
                estadisticas.put("Psicológica", estadisticas.get("Psicológica") + cantidad);
            }
        }

        // 4. Transformar a DTO y calcular el Gran Total
        List<ReporteAreaDTO> detalles = new ArrayList<>();
        long granTotal = 0L;
        
        for (Map.Entry<String, Long> entry : estadisticas.entrySet()) {
            detalles.add(new ReporteAreaDTO(entry.getKey(), entry.getValue()));
            granTotal += entry.getValue();
        }

        return new ReporteMensualResponseDTO(mes, anio, granTotal, detalles);
    }
}
