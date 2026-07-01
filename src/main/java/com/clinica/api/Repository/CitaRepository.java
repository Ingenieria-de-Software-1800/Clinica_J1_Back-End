package com.clinica.api.Repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.clinica.api.Models.CitaModel;

@Repository
public interface CitaRepository extends JpaRepository<CitaModel, UUID> {

// Comprueba si el médico ya tiene una cita exacta en esa fecha y hora (Criterio 1)
        boolean existsByMedico_IdmedicoAndFechaAndHorainicio(UUID idMedico, LocalDate fecha, LocalTime horaInicio);

        List<CitaModel> findByMedico_Empleado_Usuario_IdusuarioAndFechaOrderByHorainicioAsc(
        UUID idUsuario,
        LocalDate fecha);

        // Devuelve las citas de un médico en una fecha específica, ordenadas de la más temprana a la más tardía
        List<CitaModel> findByMedico_IdmedicoAndFechaOrderByHorainicioAsc(UUID idMedico, java.time.LocalDate fecha);

        List<CitaModel> findByEstudiante_IdestudianteOrderByFechaDescHorainicioDesc(UUID idEstudiante);

        List<CitaModel> findByMedico_IdmedicoAndFecha(UUID idMedico, java.time.LocalDate fecha);
}
