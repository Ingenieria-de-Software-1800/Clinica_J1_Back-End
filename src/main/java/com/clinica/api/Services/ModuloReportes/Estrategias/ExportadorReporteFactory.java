package com.clinica.api.Services.ModuloReportes.Estrategias;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

@Component
public class ExportadorReporteFactory {

    private final Map<String, ExportadorReporteStrategy> estrategias;

    // Spring Inyecta automáticamente todas las clases que implementen la interfaz
    public ExportadorReporteFactory(List<ExportadorReporteStrategy> exportadores) {
        estrategias = exportadores.stream()
            .collect(Collectors.toMap(e -> e.obtenerTipoFormato().toUpperCase(), e -> e));
    }

    public ExportadorReporteStrategy obtenerEstrategia(String formato) {
        ExportadorReporteStrategy estrategia = estrategias.get(formato.toUpperCase());
        if (estrategia == null) {
            throw new IllegalArgumentException("Formato de exportación no soportado: " + formato);
        }
        return estrategia;
    }

}
