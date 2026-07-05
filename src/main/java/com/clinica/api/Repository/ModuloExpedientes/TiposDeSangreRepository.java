package com.clinica.api.Repository.ModuloExpedientes;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.clinica.api.Models.ModuloExpedientes.TiposDeSangreModel;

public interface TiposDeSangreRepository extends JpaRepository<TiposDeSangreModel, UUID>{

}
