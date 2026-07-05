package com.clinica.api.Repository.ModuloCitas;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.clinica.api.Models.ModuloCitas.EstadoCitasModel;

public interface EstadoCitasRepository extends JpaRepository<EstadoCitasModel, UUID>{

    Optional<EstadoCitasModel> findByEstadoIgnoreCase(String estado);

}
