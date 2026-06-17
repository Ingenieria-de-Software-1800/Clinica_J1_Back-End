package com.clinica.api.Services;

import java.util.List;

import org.springframework.stereotype.Service;

import com.clinica.api.Models.CentroModel;
import com.clinica.api.Repository.CentroRepository;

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
