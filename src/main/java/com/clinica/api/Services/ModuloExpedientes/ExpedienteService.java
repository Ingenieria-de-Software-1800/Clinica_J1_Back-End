package com.clinica.api.Services.ModuloExpedientes;

import java.util.List;
import java.util.UUID;

import com.clinica.api.DTO.ModuloExpedientes.ActualizarTipoSangreDTO;
import com.clinica.api.DTO.ModuloExpedientes.ExpedienteDTO;
import com.clinica.api.Models.ModuloExpedientes.ExpedienteModel;

public interface ExpedienteService {
    ExpedienteModel registrarExpediente(ExpedienteDTO dto);

    ExpedienteModel buscarPorCuenta(String numeroCuenta);

    ExpedienteModel buscarPorId(UUID idExpediente);

    List<ExpedienteModel> buscarPorNombre(String terminoBusqueda);

    ExpedienteModel actualizarTipoSangre(UUID idExpediente, ActualizarTipoSangreDTO dto);
}
