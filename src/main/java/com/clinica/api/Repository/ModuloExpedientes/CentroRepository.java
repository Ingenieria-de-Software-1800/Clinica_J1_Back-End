package com.clinica.api.Repository.ModuloExpedientes;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.clinica.api.Models.ModuloExpedientes.CentroModel;

public interface CentroRepository extends JpaRepository<CentroModel, UUID>{

}
