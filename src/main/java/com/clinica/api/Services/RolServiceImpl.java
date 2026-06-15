package com.clinica.api.Services;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.clinica.api.Models.RolModel;
import com.clinica.api.Repository.RolRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor

public class RolServiceImpl implements RolService{

    private final RolRepository rolRepository;

    @Override
    public List<RolModel> obtenerRolesPermitidos(String rolOperador) {
        List<RolModel> todosLosRoles = rolRepository.findAll();

        if ("ROLE_RECEPCIONISTA".equals(rolOperador)) {
            return todosLosRoles.stream()
                    .filter(rol -> rol.getNombrerol().equalsIgnoreCase("ESTUDIANTES"))
                    .collect(Collectors.toList());
                    
        } else if ("ROLE_ADMINISTRADOR".equals(rolOperador)) {
            return todosLosRoles;
        }

        return Collections.emptyList(); 
    }


}
