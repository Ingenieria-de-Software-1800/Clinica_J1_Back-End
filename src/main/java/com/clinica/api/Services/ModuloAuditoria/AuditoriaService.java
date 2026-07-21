package com.clinica.api.Services.ModuloAuditoria;

import java.time.LocalDate;

import java.time.LocalDate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import com.clinica.api.DTO.ModuloAuditoria.AuditoriaLogResponseDTO;
import com.clinica.api.Models.Enums.AuditoriaEnum;

public interface AuditoriaService {

    //es una lista paginada de auditoria
Page<AuditoriaLogResponseDTO> buscarPorFiltros(String correoInstitucional, LocalDate desde, LocalDate hasta, AuditoriaEnum accion, Pageable pageable);


//para exportar los registros en forma de reporte CSV
byte[] exportarCsv(String correoInstitucional, LocalDate desde, LocalDate hasta, AuditoriaEnum accion);
}
