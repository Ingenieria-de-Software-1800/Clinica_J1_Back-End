package com.clinica.api.Repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.clinica.api.Models.PersonaModel;


public interface PersonaRepository extends JpaRepository<PersonaModel, UUID>{
    Optional<PersonaModel> findByDni(String dni);
}
