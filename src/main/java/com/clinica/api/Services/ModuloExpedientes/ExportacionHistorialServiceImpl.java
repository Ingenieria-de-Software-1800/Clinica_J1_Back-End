package com.clinica.api.Services.ModuloExpedientes;

import java.io.ByteArrayInputStream;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.clinica.api.Models.ModuloExpedientes.ExpedienteModel;
import com.clinica.api.Repository.ModuloExpedientes.ConsultaRepository;
import com.clinica.api.Repository.ModuloExpedientes.EstudianteInformacionRepository;
import com.clinica.api.Repository.ModuloExpedientes.EstudianteRepository;
import com.clinica.api.Repository.ModuloExpedientes.ExpedienteRepository;
import com.clinica.api.Utils.PdfGeneratorUtils;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ExportacionHistorialServiceImpl implements ExportacionHistorialService{
    
     //INYECCION DE DEPENDENCIAS
     private final ExpedienteRepository expedienteRepository;
     private final EstudianteRepository estudianteRepository;
     private final ConsultaRepository consultaRepository;
     private final EstudianteInformacionRepository estudianteInformacionRepository;
     private final PdfGeneratorUtils pdfGeneratorUtils;

     @Override
     @Transactional
     public ByteArrayInputStream exportarPdfPorEstudiante(UUID idEstudiante){
        //1. Obtener expediente BASE
        ExpedienteModel expediente = expedienteRepository.findByEstudiante_Idestudiante(idEstudiante)
            .orElseThrow(() -> new RuntimeException("Expediente no encontrado para el estudiante con ID: " + idEstudiante));
        return null;

     }
     
}
