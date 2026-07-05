package com.clinica.api.Repository.ModuloMedicos;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.clinica.api.Models.ModuloUsuarios.UnidadModel;


@Repository
public interface UnidadRepository extends JpaRepository<UnidadModel, UUID> {

}
