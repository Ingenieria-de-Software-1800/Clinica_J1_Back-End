package com.clinica.api.Repository.ModuloExpedientes;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.clinica.api.Models.ModuloMedicos.NotaPsicologicaModel;

public interface NotaPsicologicaRepository extends JpaRepository<NotaPsicologicaModel, UUID> {
    
    // Consulta para el Psicólogo: Ve todas las notas del expediente
    List<NotaPsicologicaModel> findByExpediente_IdexpedienteOrderByFechaDesc(UUID idExpediente);

    List<NotaPsicologicaModel> findByExpediente_IdexpedienteAndNotasCompartidas_MedicoDestino_IdmedicoOrderByFechaDesc(
        UUID idExpediente, 
        UUID idMedico
    );

    // Cuenta las notas (consultas psicológicas) del mes
    @Query("SELECT COUNT(n) FROM NotaPsicologicaModel n WHERE EXTRACT(MONTH FROM n.fecha) = :mes AND EXTRACT(YEAR FROM n.fecha) = :anio")
    Long contarNotasPorMesYAnio(@Param("mes") int mes, @Param("anio") int anio);

}