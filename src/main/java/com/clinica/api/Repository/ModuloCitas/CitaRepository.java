package com.clinica.api.Repository.ModuloCitas;
 
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;
 
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
 
import com.clinica.api.Models.ModuloCitas.CitaModel;
 
@Repository
public interface CitaRepository extends JpaRepository<CitaModel, UUID> {
 
// Comprueba si el médico ya tiene una cita exacta en esa fecha y hora (Criterio 1)
        @Query("SELECT COUNT(c) > 0 FROM CitaModel c WHERE c.medico.idmedico = :idMedico AND c.fecha = :fecha AND c.horainicio = :horaInicio AND LOWER(c.estadoCita.estado) NOT IN ('cancelada', 'finalizada')")
        boolean existsByMedico_IdmedicoAndFechaAndHorainicio(
            @Param("idMedico") UUID idMedico, 
            @Param("fecha") LocalDate fecha, 
            @Param("horaInicio") LocalTime horaInicio);
 
 
        List<CitaModel> findByMedico_Empleado_Usuario_IdusuarioAndFechaOrderByHorainicioAsc(
        UUID idUsuario,
        LocalDate fecha);
 
        // Devuelve las citas de un médico en una fecha específica, ordenadas de la más temprana a la más tardía
        List<CitaModel> findByMedico_IdmedicoAndFechaOrderByHorainicioAsc(UUID idMedico, java.time.LocalDate fecha);
 
        List<CitaModel> findByMedico_IdmedicoAndFecha(UUID idMedico, java.time.LocalDate fecha);
 
        // HU-37
        List<CitaModel> findByEstudiante_IdestudianteAndFechaGreaterThanEqualOrderByFechaAscHorainicioAsc(
        UUID idEstudiante, LocalDate fecha);

        //HU 30 Seguimiento
        boolean existsByConsultaOrigen_IdConsultasAndEstadoCita_EstadoNot(UUID idConsultaOrigen, String estado);

        // Seguimientos ya agendados de un médico (pasados y futuros, sin contar cancelados),
        // para responder "¿dónde veo los que ya tienen cita?" en el panel de alertas.
        List<CitaModel> findByMedico_IdmedicoAndEsSeguimientoTrueAndEstadoCita_EstadoNotOrderByFechaAscHorainicioAsc(
            UUID idMedico, String estado);
}