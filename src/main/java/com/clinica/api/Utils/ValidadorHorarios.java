package com.clinica.api.Utils;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

import com.clinica.api.DTO.ModuloMedicos.HorarioBloqueDTO;

@Component
public class ValidadorHorarios {

    // Clase interna inmutable para representar un segmento de tiempo en un día específico
    private record Intervalo(int dia, LocalTime inicio, LocalTime fin) {}

    /**
     * Valida si existe solapamiento interno en una lista de bloques horarios.
     * Transforma turnos nocturnos en dos intervalos para validarlos correctamente.
     */
    public void validarSolapamiento(List<HorarioBloqueDTO> bloques) {
        List<Intervalo> intervalos = new ArrayList<>();

        for (HorarioBloqueDTO b : bloques) {
            if (b.getHoraInicio().isBefore(b.getHoraFin())) {
                // Turno Diurno normal (Ej. 08:00 a 16:00)
                intervalos.add(new Intervalo(b.getDiaSemana(), b.getHoraInicio(), b.getHoraFin()));
            } else {
                // Turno Nocturno (Ej. 20:00 a 06:00) -> Se divide en dos segmentos
                intervalos.add(new Intervalo(b.getDiaSemana(), b.getHoraInicio(), LocalTime.MAX));
                int diaSiguiente = (b.getDiaSemana() == 7) ? 1 : b.getDiaSemana() + 1;
                intervalos.add(new Intervalo(diaSiguiente, LocalTime.MIN, b.getHoraFin()));
            }
        }

        // Algoritmo de detección de colisiones (O(N^2) que es rápido porque son pocos bloques)
        for (int i = 0; i < intervalos.size(); i++) {
            for (int j = i + 1; j < intervalos.size(); j++) {
                Intervalo i1 = intervalos.get(i);
                Intervalo i2 = intervalos.get(j);
                
                // Si caen en el mismo día, verificamos intersección
                if (i1.dia() == i2.dia()) {
                    // Condición de solapamiento: Max(inicio) < Min(fin)
                    LocalTime maxInicio = i1.inicio().isAfter(i2.inicio()) ? i1.inicio() : i2.inicio();
                    LocalTime minFin = i1.fin().isBefore(i2.fin()) ? i1.fin() : i2.fin();
                    
                    if (maxInicio.isBefore(minFin)) {
                        throw new IllegalArgumentException("Error: Existe un solapamiento en los horarios ingresados.");
                    }
                }
            }
        }
    }
}
