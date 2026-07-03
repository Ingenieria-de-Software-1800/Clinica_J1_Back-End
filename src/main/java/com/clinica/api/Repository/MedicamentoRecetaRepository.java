package com.clinica.api.Repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import com.clinica.api.Models.MedicamentoRecetaModel;

public interface MedicamentoRecetaRepository extends JpaRepository<MedicamentoRecetaModel, UUID> {

}
