package com.clinica.api.Utils;

import java.io.ByteArrayOutputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import org.springframework.stereotype.Component;

import com.clinica.api.DTO.ModuloReportes.DiagnosticoFrecuenteDTO;
import com.clinica.api.DTO.ModuloReportes.ReporteTopDiagnosticosDTO;
import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

@Component
public class PdfTopDiagnosticosGenerator {

    public byte[] generarReportePdf(ReporteTopDiagnosticosDTO data) {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document document = new Document(PageSize.A4);
            PdfWriter.getInstance(document, out);
            document.open();

            // Fuentes
            Font fontTitulo = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16);
            Font fontSubtitulo = FontFactory.getFont(FontFactory.HELVETICA, 12);
            Font fontCabeceraTabla = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11);

            // Títulos
            Paragraph titulo = new Paragraph("TOP 10 DIAGNÓSTICOS MÁS FRECUENTES", fontTitulo);
            titulo.setAlignment(Element.ALIGN_CENTER);
            document.add(titulo);

            Paragraph subtitulo = new Paragraph(
                String.format("Semestre: %s | Año: %d | Fecha de Emisión: %s", 
                data.getSemestre() == 1 ? "I (Ene - Jun)" : "II (Jul - Dic)", 
                data.getAnio(), 
                LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))), 
                fontSubtitulo
            );
            subtitulo.setAlignment(Element.ALIGN_CENTER);
            subtitulo.setSpacingAfter(20);
            document.add(subtitulo);

            // Tabla de Diagnósticos (Criterio de Aceptación 3)
            PdfPTable table = new PdfPTable(3);
            table.setWidthPercentage(100);
            table.setWidths(new float[]{2f, 3f, 1f}); // Proporción de columnas

            // Cabeceras
            String[] headers = {"Categoría", "Diagnóstico", "Frecuencia"};
            for (String header : headers) {
                PdfPCell cell = new PdfPCell(new Phrase(header, fontCabeceraTabla));
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                cell.setBackgroundColor(new java.awt.Color(220, 220, 220));
                table.addCell(cell);
            }

            // Llenado de datos (Agrupados por Categoría)
            if (data.getDiagnosticos() == null || data.getDiagnosticos().isEmpty()) {
                PdfPCell emptyCell = new PdfPCell(new Phrase("No hay diagnósticos registrados en este semestre."));
                emptyCell.setColspan(3);
                emptyCell.setHorizontalAlignment(Element.ALIGN_CENTER);
                table.addCell(emptyCell);
            } else {
                for (DiagnosticoFrecuenteDTO diag : data.getDiagnosticos()) {
                    table.addCell(new Phrase(diag.getCategoria()));
                    table.addCell(new Phrase(diag.getDiagnostico()));
                    
                    PdfPCell freqCell = new PdfPCell(new Phrase(String.valueOf(diag.getFrecuencia())));
                    freqCell.setHorizontalAlignment(Element.ALIGN_CENTER);
                    table.addCell(freqCell);
                }
            }

            document.add(table);
            document.close();
            return out.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Error generando el PDF de Diagnósticos Frecuentes", e);
        }
    }
}