package com.clinica.api;

import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import com.clinica.api.DTO.ModuloMedicos.HorarioBloqueDTO;
import com.clinica.api.Utils.ValidadorHorarios;

class ValidadorHorariosTest {

    private final ValidadorHorarios validador = new ValidadorHorarios();

    @Test
    void validarSolapamiento_SinSolapamiento_PasaCorrectamente() {
        HorarioBloqueDTO b1 = new HorarioBloqueDTO();
        b1.setDiaSemana(1); b1.setHoraInicio(LocalTime.of(8, 0)); b1.setHoraFin(LocalTime.of(12, 0));

        HorarioBloqueDTO b2 = new HorarioBloqueDTO();
        b2.setDiaSemana(1); b2.setHoraInicio(LocalTime.of(13, 0)); b2.setHoraFin(LocalTime.of(17, 0));

        assertDoesNotThrow(() -> validador.validarSolapamiento(List.of(b1, b2)));
    }

    @Test
    void validarSolapamiento_ConSolapamientoDiurno_LanzaExcepcion() {
        HorarioBloqueDTO b1 = new HorarioBloqueDTO();
        b1.setDiaSemana(2); b1.setHoraInicio(LocalTime.of(8, 0)); b1.setHoraFin(LocalTime.of(12, 0));

        HorarioBloqueDTO b2 = new HorarioBloqueDTO();
        b2.setDiaSemana(2); b2.setHoraInicio(LocalTime.of(10, 0)); b2.setHoraFin(LocalTime.of(14, 0));

        Exception ex = assertThrows(IllegalArgumentException.class, () -> validador.validarSolapamiento(List.of(b1, b2)));
        assertTrue(ex.getMessage().contains("solapamiento"));
    }

    @Test
    void validarSolapamiento_TurnoNocturnoQueCruzaMediaNoche_LoInterpretaCorrectamente() {
        // Criterio 4: Lunes 20:00 a Martes 06:00
        HorarioBloqueDTO nocturno = new HorarioBloqueDTO();
        nocturno.setDiaSemana(1); nocturno.setHoraInicio(LocalTime.of(20, 0)); nocturno.setHoraFin(LocalTime.of(6, 0));

        // Intento poner turno el Martes a las 05:00 (DEBE CHOCAR)
        HorarioBloqueDTO choqueMartes = new HorarioBloqueDTO();
        choqueMartes.setDiaSemana(2); choqueMartes.setHoraInicio(LocalTime.of(5, 0)); choqueMartes.setHoraFin(LocalTime.of(10, 0));

        Exception ex = assertThrows(IllegalArgumentException.class, () -> validador.validarSolapamiento(List.of(nocturno, choqueMartes)));
        assertTrue(ex.getMessage().contains("solapamiento"));
    }
}