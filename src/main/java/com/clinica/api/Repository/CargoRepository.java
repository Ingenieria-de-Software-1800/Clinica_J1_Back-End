package com.clinica.api.Repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.clinica.api.Models.CargoModel;
import java.util.List;


public interface CargoRepository extends JpaRepository<CargoModel, UUID>{
    Optional<CargoModel> findByNombreCargoIgnoreCase(String nombrecargo);

}
