package com.clinica.api.Repository.ModuloExpedientes;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.clinica.api.Models.ModuloExpedientes.EtsModel;

public interface EtsRepository extends JpaRepository<EtsModel, UUID> {
    List<EtsModel> findByNombreContaining(String nombre);
}