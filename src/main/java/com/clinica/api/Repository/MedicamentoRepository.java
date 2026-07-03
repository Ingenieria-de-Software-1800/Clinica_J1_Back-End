package com.clinica.api.Repository;

import com.clinica.api.Models.MedicamentoModel;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;


public interface MedicamentoRepository  extends JpaRepository<MedicamentoModel, UUID> {


}
