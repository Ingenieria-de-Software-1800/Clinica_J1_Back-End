package com.clinica.api.Services;

import java.util.List;

import org.springframework.stereotype.Service;

import com.clinica.api.Models.EmpleadoModel;
import com.clinica.api.Repository.EmpleadoRepository;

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
