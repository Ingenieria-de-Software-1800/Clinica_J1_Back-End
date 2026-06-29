package com.clinica.api.Repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.clinica.api.Models.MedicoModel;

@Repository
public interface MedicoRepository extends JpaRepository<MedicoModel, UUID> {

    // Navega por las relaciones: Medico -> Empleado -> Usuario -> correoInstitucional
    Optional<MedicoModel> findByEmpleado_Usuario_CorreoInstitucional(String correo);
    
    Optional<MedicoModel> findByEmpleado_Usuario_Idusuario(UUID idusuario);

    
}
