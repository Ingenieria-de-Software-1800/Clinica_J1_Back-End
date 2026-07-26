package com.clinica.api.Repository.ModuloMedicos;

import java.util.UUID;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.clinica.api.Models.ModuloMedicos.MedicamentoModel;


public interface MedicamentoRepository  extends JpaRepository<MedicamentoModel, UUID> {

 Optional<MedicamentoModel> findByNombreIgnoreCase(String nombre);

}
