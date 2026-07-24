package com.clinica.api.Utils;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;

import org.springframework.stereotype.Component;

import com.clinica.api.DTO.ModuloReportes.HistorialClinicoExportDTO;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfWriter;

@Component
public class OpenPdfGeneratorImpl implements PdfGeneratorUtils {

    @Override
    public ByteArrayInputStream generarHistorialClinicoPdf(HistorialClinicoExportDTO datos) {
        Document document = new Document(PageSize.LETTER);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        try {
            PdfWriter.getInstance(document, out);
            document.open();

            // Fuentes
            Font fontTitulo = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18);
            Font fontSubtitulo = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14);
            Font fontNormal = FontFactory.getFont(FontFactory.HELVETICA, 12);
            Font fontCursiva = FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 12);

            // 1. ENCABEZADO (Criterio de Aceptación 3)
            Paragraph titulo = new Paragraph("HISTORIAL CLÍNICO ESTUDIANTIL - UNAH", fontTitulo);
            titulo.setAlignment(Element.ALIGN_CENTER);
            document.add(titulo);
            document.add(new Paragraph(" "));

            document.add(new Paragraph("Nombre: " + datos.getNombreCompleto(), fontNormal));
            document.add(new Paragraph("No. Cuenta: " + datos.getNumeroCuenta(), fontNormal));
            document.add(new Paragraph("Centro: " + datos.getCentroUniversitario(), fontNormal));
            document.add(new Paragraph("Fecha de Generación: " + datos.getFechaGeneracion(), fontNormal));
            document.add(new Paragraph("--------------------------------------------------"));

            // 2. DATOS DEL EXPEDIENTE
            document.add(new Paragraph("1. DATOS FÍSICOS Y MÉDICOS", fontSubtitulo));
            document.add(new Paragraph("Tipo de Sangre: " + datos.getTipoSangre(), fontNormal));
            document.add(new Paragraph("Alergias: " + datos.getAlergias(), fontNormal));
            document.add(new Paragraph("Estatura: " + datos.getEstatura() + " m | Peso: " + datos.getPeso() + " kg", fontNormal));
            document.add(new Paragraph(" "));

            // 3. CONSULTAS MÉDICAS (Criterio de Aceptación 2: "Sin registros")
            document.add(new Paragraph("2. HISTORIAL DE CONSULTAS", fontSubtitulo));
            if (datos.getConsultas() == null || datos.getConsultas().isEmpty()) {
                document.add(new Paragraph("Sin registros en esta sección.", fontCursiva));
            } else {
                for (var consulta : datos.getConsultas()) {
                    document.add(new Paragraph("Fecha: " + consulta.getFecha() + " | Reposo: " + consulta.getDiasReposo() + " días", fontNormal));
                    document.add(new Paragraph("Diagnóstico: " + consulta.getDiagnostico(), fontNormal));
                    document.add(new Paragraph(" "));
                }
            }

            // 4. RECETAS MÉDICAS
            document.add(new Paragraph("3. RECETAS EMITIDAS", fontSubtitulo));
            if (datos.getRecetas() == null || datos.getRecetas().isEmpty()) {
                document.add(new Paragraph("Sin registros en esta sección.", fontCursiva));
            } else {
                for (var receta : datos.getRecetas()) {
                    document.add(new Paragraph("Fecha: " + receta.getFecha() + " | Dr. " + receta.getMedico(), fontNormal));
                    document.add(new Paragraph("Medicamentos: " + receta.getMedicamentosDetalle(), fontNormal));
                    document.add(new Paragraph(" "));
                }
            }

            // 5. NOTAS PSICOLÓGICAS
            document.add(new Paragraph("4. NOTAS PSICOLÓGICAS", fontSubtitulo));
            if (datos.getNotasPsicologicas() == null || datos.getNotasPsicologicas().isEmpty()) {
                document.add(new Paragraph("Sin registros en esta sección.", fontCursiva));
            } else {
                for (var nota : datos.getNotasPsicologicas()) {
                    document.add(new Paragraph("Fecha: " + nota.getFecha() + " | Psi. " + nota.getPsicologo(), fontNormal));
                    document.add(new Paragraph("Nota: " + nota.getContenido(), fontNormal));
                    document.add(new Paragraph(" "));
                }
            }

            document.close();
        } catch (DocumentException ex) {
            throw new RuntimeException("Error al generar el documento PDF", ex);
        }

        return new ByteArrayInputStream(out.toByteArray());
    }
}