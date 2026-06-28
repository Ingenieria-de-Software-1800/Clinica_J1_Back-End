package com.clinica.api.Services;

import java.util.UUID;

import com.clinica.api.DTO.ConstanciaIncapacidadDTO;

public interface DocumentoService {

    ConstanciaIncapacidadDTO generarConstanciaIncapacidadDTO (UUID idConsulta);

}
