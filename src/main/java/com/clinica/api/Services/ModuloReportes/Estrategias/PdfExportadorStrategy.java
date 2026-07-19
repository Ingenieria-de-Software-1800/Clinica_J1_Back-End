package com.clinica.api.Services.ModuloReportes.Estrategias;

import java.io.ByteArrayOutputStream;

import org.springframework.stereotype.Component;

import com.clinica.api.DTO.ModuloReportes.ReporteAreaDTO;
import com.clinica.api.DTO.ModuloReportes.ReporteMensualResponseDTO;
import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfWriter;

@Component
public class PdfExportadorStrategy implements ExportadorReporteStrategy {

    @Override
    public String obtenerTipoFormato() { return "PDF"; }

    @Override
    public byte[] exportarDatos(ReporteMensualResponseDTO data) {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document document = new Document();
            PdfWriter.getInstance(document, out);
            document.open();

            Font fontTitulo = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18);
            Paragraph titulo = new Paragraph("Reporte de Consultas: Mes " + data.getMes() + " / " + data.getAnio(), fontTitulo);
            titulo.setAlignment(Element.ALIGN_CENTER);
            titulo.setSpacingAfter(20);
            document.add(titulo);

            for (ReporteAreaDTO area : data.getDetallesPorArea()) {
                document.add(new Paragraph("Área " + area.getArea() + ": " + area.getCantidad() + " atenciones."));
            }
            
            document.add(new Paragraph("\nTotal de Atenciones: " + data.getTotalConsultas(), fontTitulo));
            document.close();
            return out.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Error generando PDF", e);
        }
    }
}