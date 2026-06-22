package com.clinica.api.Repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.clinica.api.Models.CitaModel;

@Repository
public interface CitaRepository extends JpaRepository<CitaModel, UUID> {

// Comprueba si el médico ya tiene una cita exacta en esa fecha y hora (Criterio 1)
        boolean existsByMedico_IdmedicoAndFechaAndHoraInicio(UUID idMedico, LocalDate fecha, LocalTime horaInicio);

        List<CitaModel> findByMedico_Empleado_Usuario_IdusuarioAndFechaOrderByHorainicioAsc(
        UUID idUsuario,
        LocalDate fecha);

        @Query("""
    SELECT COUNT(c) > 0 FROM CitaModel c
    WHERE c.medico.idmedico = :idMedico
      AND c.fecha           = :fecha
      AND c.horainicio      = :horainicio
      AND c.idcita         <> :idCitaExcluida
    """)
boolean existeConflictoReprogramacionCita(
        @Param("idMedico")       UUID idMedico,
        @Param("fecha")          LocalDate fecha,
        @Param("horainicio")     LocalTime horainicio,
        @Param("idCitaExcluida") UUID idCitaExcluida);

}
