package com.clinica.api.Repository.ModuloUsuarios;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.clinica.api.Models.ModuloUsuarios.CargoModel;


public interface CargoRepository extends JpaRepository<CargoModel, UUID>{
    Optional<CargoModel> findByNombreCargoIgnoreCase(String nombreCargo);

}
