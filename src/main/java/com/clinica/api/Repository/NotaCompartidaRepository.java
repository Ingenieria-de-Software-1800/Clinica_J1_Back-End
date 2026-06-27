package com.clinica.api.Repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.clinica.api.Models.NotaCompartidaModel;

@Repository
public interface NotaCompartidaRepository extends JpaRepository<NotaCompartidaModel, UUID> {
    boolean existsByNota_IdNotaAndMedicoDestino_Idmedico(UUID idNota, UUID idMedicoDestino);


}
