package com.clinica.api.Repository.ModuloExpedientes;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.clinica.api.Models.ModuloExpedientes.ExpedienteModel;

@Repository
public interface ExpedienteRepository extends JpaRepository<ExpedienteModel, UUID> {
    
    // Consulta delegada a la relación con Estudiante para buscar por número de cuenta
    Optional<ExpedienteModel> findByEstudianteNoCuenta(String numeroCuenta);


    List<ExpedienteModel> findByEstudiante_Persona_PrimerNombreContainingIgnoreCaseOrEstudiante_Persona_PrimerApellidoContainingIgnoreCase(String primerNombre, String primerApellido);    
    
    // Verificación booleana ultra rápida para evitar duplicados (Regla 1:1)
    boolean existsByEstudianteIdestudiante(UUID idEstudiante);
}
