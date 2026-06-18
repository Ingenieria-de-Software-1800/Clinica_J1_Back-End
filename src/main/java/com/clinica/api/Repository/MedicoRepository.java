package com.clinica.api.Repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.clinica.api.Models.MedicoModel;

@Repository
public interface MedicoRepository extends JpaRepository<MedicoModel, UUID> {

    
}
