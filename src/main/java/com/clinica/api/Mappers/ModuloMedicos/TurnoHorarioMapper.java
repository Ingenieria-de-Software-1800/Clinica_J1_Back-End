package com.clinica.api.Mappers.ModuloMedicos;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

import com.clinica.api.DTO.ModuloMedicos.HorarioBloqueDTO;
import com.clinica.api.Models.Enums.TurnoEnum;

/**
 * Responsabilidad única: traducir un TurnoEnum a su representación
 * como lista de bloques horarios para Lunes–Viernes.
 *
 * Al ser un @Component, Spring lo gestiona como singleton y puede
 * inyectarse en cualquier servicio que lo necesite.
 */
@Component
public class TurnoHorarioMapper {

    public List<HorarioBloqueDTO> convertirTurnoABloques(TurnoEnum turno) {
        LocalTime inicio;
        LocalTime fin;

        switch (turno) {
            case MATUTINO   -> { inicio = LocalTime.of(7, 0);  fin = LocalTime.of(13, 0); }
            case VESPERTINO -> { inicio = LocalTime.of(13, 0); fin = LocalTime.of(19, 0); }
            case NOCTURNO   -> { inicio = LocalTime.of(19, 0); fin = LocalTime.of(7, 0);  } // Cruce de medianoche
            default -> throw new IllegalArgumentException("Turno no reconocido: " + turno);
        }

        List<HorarioBloqueDTO> bloques = new ArrayList<>();
        for (int dia = 1; dia <= 5; dia++) {
            HorarioBloqueDTO dto = new HorarioBloqueDTO();
            dto.setDiaSemana(dia);
            dto.setHoraInicio(inicio);
            dto.setHoraFin(fin);
            bloques.add(dto);
        }
        return bloques;
    }
}