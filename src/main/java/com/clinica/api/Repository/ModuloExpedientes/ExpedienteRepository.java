package com.clinica.api.Repository.ModuloExpedientes;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.clinica.api.DTO.ModuloBusquedaSemantica.BusquedaSemanticaExpedienteDTO;
import com.clinica.api.Models.ModuloExpedientes.ExpedienteModel;

@Repository
public interface ExpedienteRepository extends JpaRepository<ExpedienteModel, UUID> {
    
    // Consulta delegada a la relación con Estudiante para buscar por número de cuenta
    Optional<ExpedienteModel> findByEstudianteNoCuenta(String numeroCuenta);


    List<ExpedienteModel> findByEstudiante_Persona_PrimerNombreContainingIgnoreCaseOrEstudiante_Persona_PrimerApellidoContainingIgnoreCase(String primerNombre, String primerApellido);    
    
    // Verificación booleana ultra rápida para evitar duplicados (Regla 1:1)
    boolean existsByEstudianteIdestudiante(UUID idEstudiante);

    @Query(value = """
        WITH Coincidencias AS (
            SELECT 
                e.idexpediente AS idExpediente,
                p.primernombre || ' ' || p.primerapellido AS nombreCompleto,
                -- Muestra en la tarjeta el texto donde hubo coincidencia (prioridad a diagnóstico, luego síntomas, luego alergias)
                COALESCE(c.diagnostico, c.sintomas, e.alergias) AS fragmentoRelevante,
                ts_rank(
                    setweight(to_tsvector('spanish', COALESCE(c.diagnostico, '') || ' ' || COALESCE(c.sintomas, '')), 'A') || 
                    setweight(to_tsvector('spanish', COALESCE(e.alergias, '')), 'B'), 
                    plainto_tsquery('spanish', :texto)
                ) AS relevancia
            FROM expedientes.expedientes e
            JOIN estudiantes.estudiantes est ON e.idestudiante = est.idestudiante
            JOIN personas.personas p ON est.idpersona = p.idpersona
            LEFT JOIN expedientes.consultas c ON e.idexpediente = c.idexpediente
            WHERE 
                to_tsvector('spanish', COALESCE(c.diagnostico, '') || ' ' || COALESCE(c.sintomas, '')) @@ plainto_tsquery('spanish', :texto)
                OR 
                to_tsvector('spanish', COALESCE(e.alergias, '')) @@ plainto_tsquery('spanish', :texto)
        ),
        UnicosPorPaciente AS (
            -- Nos quedamos con la mejor coincidencia por paciente para evitar que salga 5 veces si vino 5 veces por "asma"
            SELECT DISTINCT ON (idExpediente) *
            FROM Coincidencias
            ORDER BY idExpediente, relevancia DESC
        )
        SELECT * 
        FROM UnicosPorPaciente 
        ORDER BY relevancia DESC 
        LIMIT 20
    """, nativeQuery = true)
    List<BusquedaSemanticaExpedienteDTO> buscarPorTextoLibreSemantico(@Param("texto") String texto);
}

