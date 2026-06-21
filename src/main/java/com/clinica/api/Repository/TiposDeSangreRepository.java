package com.clinica.api.Repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.clinica.api.Models.TiposDeSangreModel;

public interface TiposDeSangreRepository extends JpaRepository<TiposDeSangreModel, UUID>{

}
