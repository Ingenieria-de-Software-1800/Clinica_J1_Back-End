package com.clinica.api.Services.ModuloExpedientes;

import java.util.List;

import org.springframework.stereotype.Service;

import com.clinica.api.Models.ModuloExpedientes.CentroModel;
import com.clinica.api.Repository.ModuloExpedientes.CentroRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor

public class CentroServiceImpl implements CentroService{

    private final CentroRepository centroRepository;

    @Override
    public List<CentroModel> obtenerTodosLosCentros(){
        return centroRepository.findAll();
    }

}
