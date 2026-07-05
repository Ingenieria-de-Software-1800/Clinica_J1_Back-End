package com.clinica.api.Repository.ModuloMedicos;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.clinica.api.Models.ModuloMedicos.MedicamentoRecetaModel;

public interface MedicamentoRecetaRepository extends JpaRepository<MedicamentoRecetaModel, UUID> {

}
