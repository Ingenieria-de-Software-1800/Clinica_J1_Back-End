package com.clinica.api.Services;

import java.util.List;

import com.clinica.api.DTO.ExpedienteDTO;
import com.clinica.api.Models.ExpedienteModel;

public interface  ExpedienteService {
    ExpedienteModel registrarExpediente(ExpedienteDTO dto);

    ExpedienteModel buscarPorCuenta(String numeroCuenta);

    List<ExpedienteModel> buscarPorNombre(String terminoBusqueda);
}
