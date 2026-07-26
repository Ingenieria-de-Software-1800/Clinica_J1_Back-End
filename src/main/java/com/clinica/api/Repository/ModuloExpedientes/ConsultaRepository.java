package com.clinica.api.Repository.ModuloExpedientes;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.clinica.api.Models.ModuloExpedientes.ConsultaModel;

@Repository
public interface  ConsultaRepository extends JpaRepository<ConsultaModel, UUID> {

    //Para el historial ordenado en una lista
    List<ConsultaModel> findByExpediente_IdexpedienteOrderByFechaDesc(UUID idExpediente);

    boolean existsByCita_Idcita(UUID idCita);

    //HU-19 OBTENER LA BANDEJA DE SEGUIMIENTOS PENDIENTES

    @Query("""
            SELECT c FROM ConsultaModel c
            LEFT JOIN FETCH c.expediente exp
            LEFT JOIN FETCH exp.estudiante est
            LEFT JOIN FETCH est.persona
            LEFT JOIN FETCH c.cita ci
            LEFT JOIN FETCH ci.medico med
            LEFT JOIN FETCH med.empleado emp
            LEFT JOIN FETCH emp.persona
            WHERE c.requireSeguimiento = true
            AND c.estadoSeguimiento = :estado
            ORDER BY c.fechaSeguimiento ASC
            """)
    List<ConsultaModel> findByRequireSeguimientoTrueAndEstadoSeguimientoOrderByFechaSeguimientoAsc(@Param("estado") String estado);

    // para la HU 30 obtener la lista de seguimientos 
    List<ConsultaModel> findByRequireSeguimientoTrueAndFechaSeguimientoBeforeAndCita_Medico_IdmedicoOrderByFechaSeguimientoAsc(LocalDate hoy, UUID idMedico);

    // Agrupa por el campo (ej. General, Odontología) para un mes y año específico
    @Query("SELECT c.campo, COUNT(c) FROM ConsultaModel c WHERE EXTRACT(MONTH FROM c.fecha) = :mes AND EXTRACT(YEAR FROM c.fecha) = :anio GROUP BY c.campo")
    List<Object[]> contarConsultasPorCampoYMes(@Param("mes") int mes, @Param("anio") int anio);

    //HU-38 Historia de Usuario (HU-38: Reporte de Diagnósticos Más Frecuentes)
    @Query(value = """
        SELECT 
            COALESCE(c.campo, 'Sin Categoría Asignada') AS categoria,
            TRIM(SUBSTRING(c.diagnostico FROM 'DIAGNÓSTICO:\\s*(.*?)\\s*TRATAMIENTO:')) AS diagnostico,
            COUNT(c.idconsultas) AS frecuencia
        FROM expedientes.consultas c
        WHERE EXTRACT(YEAR FROM c.fecha) = :anio
        AND EXTRACT(MONTH FROM c.fecha) BETWEEN :mesInicio AND :mesFin
        GROUP BY categoria, TRIM(SUBSTRING(c.diagnostico FROM 'DIAGNÓSTICO:\\s*(.*?)\\s*TRATAMIENTO:'))
        ORDER BY frecuencia DESC
        LIMIT 10
        """, nativeQuery = true)
    List<Object[]> obtenerTopDiagnosticosPorSemestreRaw(
            @Param("anio") int anio,
            @Param("mesInicio") int mesInicio,
            @Param("mesFin") int mesFin);// Pasaremos un PageRequest.of(0, 10) desde el servicio
}