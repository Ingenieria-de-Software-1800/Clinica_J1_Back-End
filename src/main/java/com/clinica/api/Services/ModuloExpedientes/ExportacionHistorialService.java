package com.clinica.api.Services.ModuloExpedientes;

import java.io.ByteArrayInputStream;
import java.util.UUID;

public interface ExportacionHistorialService {
    ByteArrayInputStream exportarPdfPorEstudiante(UUID idEstudiante);

}
