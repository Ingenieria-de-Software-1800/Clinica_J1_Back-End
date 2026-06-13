package com.clinica.api.Repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.clinica.api.Models.RolModel;
import com.clinica.api.Models.UsuarioModel;

@Repository
public interface UsuarioRepository  extends JpaRepository<RolModel, UUID>{
Optional<UsuarioModel> findByCorreoInstitucional(String correoInstitucional);

}
