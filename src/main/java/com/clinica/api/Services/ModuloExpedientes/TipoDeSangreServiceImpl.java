package com.clinica.api.Services.ModuloExpedientes;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.clinica.api.DTO.ModuloExpedientes.TipoSangreDTO;
import com.clinica.api.Repository.ModuloExpedientes.TiposDeSangreRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TipoDeSangreServiceImpl implements TipoDeSangreService{


    private final TiposDeSangreRepository tiposDeSangreRepository;

    @Override
    public List<TipoSangreDTO> obtenerTodosLosTipos() {
        return tiposDeSangreRepository.findAll().stream()
            .map(modelo -> {
                TipoSangreDTO dto = new TipoSangreDTO();
                dto.setIdTipoSangre(modelo.getIdTipoSangre()); // Ajusta el nombre del getter si es diferente
                dto.setTipoSangre(modelo.getTipoSangre());     // Ajusta el nombre del getter si es diferente
                return dto;
            })
            .collect(Collectors.toList());
    }

}
