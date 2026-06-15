package com.clinica.api.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.clinica.api.Models.ExpedienteModel;

@Repository
public interface ExpedienteRepository extends JpaRepository<ExpedienteModel, UUID> {
    
    // Consulta delegada a la relación con Estudiante para buscar por número de cuenta
    Optional<ExpedienteModel> findByEstudianteNumeroCuenta(String numeroCuenta);


    List<ExpedienteModel> findByEstudiante_Usuario_Persona_PrimernombreContainingIgnoreCaseOrEstudiante_Usuario_Persona_PrimerapellidoContainingIgnoreCase(String primernombre, String primerapellido);
    
    
    // Verificación booleana ultra rápida para evitar duplicados (Regla 1:1)
    boolean existsByEstudianteIdestudiante(UUID idEstudiante);
}
