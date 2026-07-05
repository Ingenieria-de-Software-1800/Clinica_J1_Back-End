package com.clinica.api.Repository.ModuloUsuarios;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.clinica.api.Models.ModuloUsuarios.EspecialidadModel;

@Repository

public interface EspecialidadRepository extends JpaRepository<EspecialidadModel, UUID> {

}
