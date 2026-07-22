package com.clinica.api.Services.ModuloBusquedaSemantica;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.clinica.api.DTO.ModuloBusquedaSemantica.BusquedaSemanticaExpedienteDTO;
import com.clinica.api.Repository.ModuloExpedientes.ExpedienteRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class BusquedaServiceImpl implements BusquedaSemanticaService{

    private final ExpedienteRepository expedienteRepository;

    @Override
    @Transactional
    public List<BusquedaSemanticaExpedienteDTO> realizarBusqueda(String textoBusqueda){
        if(textoBusqueda == null || textoBusqueda.trim().length()<3){
            return Collections.emptyList();
        }

        String textoLimpio = textoBusqueda.trim().replaceAll("[^a-zA-ZáéíóúÁÉÍÓÚñÑ0-9\\s]", "");
        // 1. Obtenemos las interfaces proxy desde la Base de Datos
        List<BusquedaSemanticaExpedienteDTO> proyecciones = expedienteRepository.buscarPorTextoLibreSemantico(textoLimpio);

        // 2. Mapeamos las proyecciones a nuestro DTO concreto
        return proyecciones.stream()
                .map(p -> new BusquedaSemanticaExpedienteDTO(
                        p.getIdExpediente(), // Convertimos de String a UUID aquí
                        p.getNombreCompleto(),
                        p.getFragmentoRelevante(),
                        p.getRelevancia()
                ))
                .collect(Collectors.toList());

    }

}
