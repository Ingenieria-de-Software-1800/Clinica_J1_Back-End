package com.clinica.api.Services.ModuloUsuarios;

import java.util.List;

import org.springframework.stereotype.Service;

import com.clinica.api.Models.ModuloUsuarios.EmpleadoModel;
import com.clinica.api.Repository.ModuloUsuarios.EmpleadoRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor

public class EmpleadoServiceImpl implements EmpleadoService{

    private final EmpleadoRepository empleadoRepository;
    
    @Override
    public List<EmpleadoModel> obtenerTodosLosUsuarios(){
        return empleadoRepository.findAll();

    }

}
