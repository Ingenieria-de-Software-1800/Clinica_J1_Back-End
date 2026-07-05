package com.clinica.api.Services.ModuloExpedientes;

import java.util.List;

import org.springframework.stereotype.Service;

import com.clinica.api.Models.ModuloExpedientes.EtsModel;
import com.clinica.api.Repository.ModuloExpedientes.EtsRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor

public class EtsServiceImpl  implements EtsService{

    private final EtsRepository etsRepository;


    @Override
    public List<EtsModel> obtenerTodasLasEts(){

        return etsRepository.findAll();
    }

}
