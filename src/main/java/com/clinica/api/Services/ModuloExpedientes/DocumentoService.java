package com.clinica.api.Services.ModuloExpedientes;

import java.util.UUID;

import com.clinica.api.DTO.ModuloExpedientes.ConstanciaIncapacidadDTO;

public interface DocumentoService {

    ConstanciaIncapacidadDTO generarConstanciaIncapacidadDTO (UUID idConsulta);

}
