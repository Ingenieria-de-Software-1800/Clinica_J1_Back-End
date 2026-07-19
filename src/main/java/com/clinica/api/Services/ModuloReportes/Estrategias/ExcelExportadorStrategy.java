package com.clinica.api.Services.ModuloReportes.Estrategias;

import java.io.ByteArrayOutputStream;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Component;

import com.clinica.api.DTO.ModuloReportes.ReporteAreaDTO;
import com.clinica.api.DTO.ModuloReportes.ReporteMensualResponseDTO;

@Component
public class ExcelExportadorStrategy implements ExportadorReporteStrategy {

    @Override
    public String obtenerTipoFormato() { return "EXCEL"; }

    @Override
    public byte[] exportarDatos(ReporteMensualResponseDTO data) {
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("Reporte Mensual");

            Row headerRow = sheet.createRow(0);
            headerRow.createCell(0).setCellValue("Área Clínica");
            headerRow.createCell(1).setCellValue("Cantidad de Atenciones");

            int rowIdx = 1;
            for (ReporteAreaDTO area : data.getDetallesPorArea()) {
                Row row = sheet.createRow(rowIdx++);
                row.createCell(0).setCellValue(area.getArea());
                row.createCell(1).setCellValue(area.getCantidad());
            }

            Row totalRow = sheet.createRow(rowIdx + 1);
            totalRow.createCell(0).setCellValue("TOTAL");
            totalRow.createCell(1).setCellValue(data.getTotalConsultas());

            workbook.write(out);
            return out.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Error generando Excel", e);
        }
    }
}