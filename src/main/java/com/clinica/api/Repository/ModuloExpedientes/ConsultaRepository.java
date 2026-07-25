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

    List<ConsultaModel> findByRequireSeguimientoTrueAndEstadoSeguimientoOrderByFechaSeguimientoAsc(String estado);

    // para la HU 30 obtener la lista de seguimientos 
    List<ConsultaModel> findByRequireSeguimientoTrueAndFechaSeguimientoBeforeAndCita_Medico_IdmedicoOrderByFechaSeguimientoAsc(LocalDate hoy, UUID idMedico);

    // Agrupa por el campo (ej. General, Odontología) para un mes y año específico
    @Query("SELECT c.campo, COUNT(c) FROM ConsultaModel c WHERE EXTRACT(MONTH FROM c.fecha) = :mes AND EXTRACT(YEAR FROM c.fecha) = :anio GROUP BY c.campo")
    List<Object[]> contarConsultasPorCampoYMes(@Param("mes") int mes, @Param("anio") int anio);
}
