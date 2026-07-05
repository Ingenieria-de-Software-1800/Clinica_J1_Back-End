package com.clinica.api.Repository.ModuloLogin;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.clinica.api.Models.ModuloUsuarios.UsuarioModel;

@Repository
public interface UsuarioRepository  extends JpaRepository<UsuarioModel, UUID>{
Optional<UsuarioModel> findByCorreoInstitucional(String correoInstitucional);

}
