package com.clinica.api.Repository.ModuloLogin;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.clinica.api.Models.ModuloUsuarios.RolModel;

@Repository

public interface RolRepository extends JpaRepository<RolModel, UUID>{

}