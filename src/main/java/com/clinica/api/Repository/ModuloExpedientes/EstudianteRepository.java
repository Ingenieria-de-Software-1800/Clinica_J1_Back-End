package com.clinica.api.Repository.ModuloExpedientes;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.clinica.api.Models.ModuloExpedientes.EstudiantesModel;

public interface EstudianteRepository extends JpaRepository<EstudiantesModel, UUID>{


    Optional<EstudiantesModel> findByNoCuenta(String noCuenta);

    //fix 37
    Optional<EstudiantesModel> findByUsuario_CorreoInstitucional(String corrreoInstitucional);
}
