package com.clinica.api.Repository.ModuloMedicos;

import java.util.List;
import java.util.UUID;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.clinica.api.Models.ModuloMedicos.RecetaMedicaModel;

public interface RecetaRepository extends JpaRepository<RecetaMedicaModel, UUID> {


//Lista (se mantiene: se usa para chequeos de existencia con isEmpty(),
// donde el orden no importa)
    List<RecetaMedicaModel> findByConsulta_IdConsultas(UUID idConsulta);

   
    Optional<RecetaMedicaModel> findFirstByConsulta_IdConsultasOrderByFechaEmisionDesc(UUID idConsulta);

    //se usa para imprimir receta
   /** @Query("""
            SELECT DISTINCT r FROM RecetaMedicaModel r
            LEFT JOIN FETCH r.consulta
            LEFT JOIN FETCH r.estudiante est
            LEFT JOIN FETCH est.persona
            LEFT JOIN FETCH r.medico med
            LEFT JOIN FETCH med.empleado emp
            LEFT JOIN FETCH emp.persona
            LEFT JOIN FETCH med.especialidad
            LEFT JOIN FETCH r.detallesReceta det
            LEFT JOIN FETCH det.medicamento medi
            LEFT JOIN FETCH medi.unidad
            WHERE r.idReceta = :idReceta
            """)
    */
    //Optional<RecetaMedicaModel> findFullById(@Param("idReceta") UUID idReceta);
}