package com.clinica.api.Repository;

import com.clinica.api.Models.UnidadModel;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;


@Repository
public interface UnidadRepository extends JpaRepository<UnidadModel, UUID> {

}
