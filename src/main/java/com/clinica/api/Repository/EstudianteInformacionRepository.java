package com.clinica.api.Repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.clinica.api.Models.EstudianteInformacionModel;

@Repository
public interface EstudianteInformacionRepository extends JpaRepository<EstudianteInformacionModel, UUID> {
    
    // Busca si el estudiante ya tiene sus datos físicos registrados
    Optional<EstudianteInformacionModel> findByEstudiante_Idestudiante(UUID idEstudiante);

}