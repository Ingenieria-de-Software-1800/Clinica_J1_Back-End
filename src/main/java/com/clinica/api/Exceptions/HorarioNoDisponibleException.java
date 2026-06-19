package com.clinica.api.Exceptions;

public class HorarioNoDisponibleException extends RuntimeException {

    // Se lanza cuando se intenta agendar una cita en horario ocupado (no permite traslape)
    
    public HorarioNoDisponibleException(String message) {
        super(message);
    }

}
