package com.clinica.api.Repository.ModuloMedicos;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.clinica.api.Models.ModuloMedicos.MedicoModel;

@Repository
public interface MedicoRepository extends JpaRepository<MedicoModel, UUID> {

    // Navega por las relaciones: Medico -> Empleado -> Usuario -> correoInstitucional
    Optional<MedicoModel> findByEmpleado_Usuario_CorreoInstitucional(String correo);
    
    Optional<MedicoModel> findByEmpleado_Usuario_Idusuario(UUID idusuario);

    /**
     * SOLUCIÓN N+1 (Listado de Médicos):
     * Trae al médico junto con su empleado, persona y especialidad en 1 sola consulta (INNER JOIN).
     */
    @Query("SELECT m FROM MedicoModel m " +
           "JOIN FETCH m.empleado e " +
           "JOIN FETCH e.persona p " +
           "JOIN FETCH m.especialidad es")
    List<MedicoModel> findAllWithDetails();

    /**
     * SOLUCIÓN N+1 (Gestión de Horarios):
     * Trae al médico con toda su lista de horarios cargada en memoria en 1 sola consulta (LEFT JOIN).
     */
    @Query("SELECT m FROM MedicoModel m " +
           "LEFT JOIN FETCH m.horarios " +
           "WHERE m.idmedico = :idMedico")
    Optional<MedicoModel> findByIdWithHorarios(@Param("idMedico") UUID idMedico);



    
}
