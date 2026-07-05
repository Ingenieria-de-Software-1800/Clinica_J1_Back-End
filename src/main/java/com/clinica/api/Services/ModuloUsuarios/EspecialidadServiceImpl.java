package com.clinica.api.Services.ModuloUsuarios;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.clinica.api.DTO.ModuloUsuarios.EspecialidadDTO;
import com.clinica.api.Repository.ModuloUsuarios.EspecialidadRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor

public class EspecialidadServiceImpl implements EspecialidadService{

    private final EspecialidadRepository especialidadRepository;

    @Override
    @Transactional
    public List<EspecialidadDTO> obtenerTodas() {
        return especialidadRepository.findAll().stream()
                .map(esp -> new EspecialidadDTO(esp.getIdespecialidad(), esp.getNombreespecialidad()))
                .collect(Collectors.toList());

    }
}
