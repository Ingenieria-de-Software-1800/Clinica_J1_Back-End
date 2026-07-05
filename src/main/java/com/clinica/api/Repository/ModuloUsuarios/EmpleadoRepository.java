package com.clinica.api.Repository.ModuloUsuarios;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.clinica.api.Models.ModuloUsuarios.EmpleadoModel;

public interface EmpleadoRepository extends JpaRepository<EmpleadoModel, UUID>{
    

    @EntityGraph(attributePaths = {"persona", "usuario", "usuario.rol"})
    @Override
    List<EmpleadoModel> findAll();

    Optional<EmpleadoModel> findByUsuario_Idusuario(UUID idusuario);
}
