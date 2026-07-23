package com.clinica.api.Utils;

import java.io.ByteArrayInputStream;

import com.clinica.api.DTO.ModuloReportes.HistorialClinicoExportDTO;

public interface PdfGeneratorUtils {
    ByteArrayInputStream generarHistorialClinicoPdf(HistorialClinicoExportDTO datos);
}