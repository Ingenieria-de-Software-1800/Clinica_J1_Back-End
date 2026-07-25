package com.clinica.api.Repository.ModuloExpedientes;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.clinica.api.Models.ModuloExpedientes.SeguimientoAtencionModel;

@Repository
public interface SeguimientoAtencionRepository extends JpaRepository<SeguimientoAtencionModel, UUID>{

    boolean existsByConsultaOrigen_IdConsultas(UUID idConsultaOrigen);

}
