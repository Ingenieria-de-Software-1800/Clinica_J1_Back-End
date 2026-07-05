package com.clinica.api.Services.ModuloUsuarios;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.clinica.api.Models.ModuloUsuarios.RolModel;
import com.clinica.api.Repository.ModuloLogin.RolRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor

public class RolServiceImpl implements RolService{

    private final RolRepository rolRepository;

    @Override
    public List<RolModel> obtenerRolesPermitidos(String rolOperador) {
        List<RolModel> todosLosRoles = rolRepository.findAll();

        if ("RECEPCIONISTA".equals(rolOperador)) {
            return todosLosRoles.stream()
                    .filter(rol -> rol.getNombrerol().equalsIgnoreCase("ESTUDIANTES"))
                    .collect(Collectors.toList());
                    
        } else if ("ADMINISTRADOR".equals(rolOperador)) {
            return todosLosRoles;
        }

        return Collections.emptyList(); 
    }


}
