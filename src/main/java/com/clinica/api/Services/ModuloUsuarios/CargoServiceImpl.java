package com.clinica.api.Services.ModuloUsuarios;

import java.util.List;

import org.springframework.stereotype.Service;

import com.clinica.api.Models.ModuloUsuarios.CargoModel;
import com.clinica.api.Repository.ModuloUsuarios.CargoRepository;

import lombok.RequiredArgsConstructor;


@Service
@RequiredArgsConstructor
public class CargoServiceImpl implements CargoService{

    private final CargoRepository cargoRepository;

    @Override
    public List<CargoModel> obtenerTodosLosCargos(){
        return cargoRepository.findAll();

    }

}
