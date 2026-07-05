package com.clinica.api.Repository.ModuloMedicos;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.clinica.api.Models.ModuloMedicos.RecetaMedicaModel;

public interface RecetaRepository extends JpaRepository<RecetaMedicaModel, UUID> {

//Lista
    List<RecetaMedicaModel> findByConsulta_IdConsultas(UUID idConsulta);

}
