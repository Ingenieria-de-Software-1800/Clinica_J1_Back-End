package com.clinica.api.Mappers.ModuloExpedientes;

import java.util.UUID;

import org.springframework.stereotype.Component;

import com.clinica.api.Models.ModuloExpedientes.ConsultaModel;
import com.clinica.api.Models.ModuloUsuarios.PersonaModel;


@Component
public class SeguimientoMapper {

public UUID obtenerIdEstudiante(ConsultaModel consulta) {
        if (consulta.getExpediente() != null && consulta.getExpediente().getEstudiante() != null) {
            return consulta.getExpediente().getEstudiante().getIdestudiante();
        }
        return null;
    }
 
    public String obtenerNumeroCuenta(ConsultaModel consulta) {
        if (consulta.getExpediente() != null && consulta.getExpediente().getEstudiante() != null) {
            String noCuenta = consulta.getExpediente().getEstudiante().getNoCuenta();
            return noCuenta != null ? noCuenta : "N/A";
        }
        return "N/A";
    }
 
    public String obtenerNombrePaciente(ConsultaModel consulta) {
        if (consulta.getExpediente() != null
                && consulta.getExpediente().getEstudiante() != null
                && consulta.getExpediente().getEstudiante().getPersona() != null) {
            PersonaModel persona = consulta.getExpediente().getEstudiante().getPersona();
            return construirNombreCompleto(persona);
        }
        return "Paciente No Registrado";
    }
 
    public UUID obtenerIdMedico(ConsultaModel consulta) {
        if (consulta.getCita() != null && consulta.getCita().getMedico() != null) {
            return consulta.getCita().getMedico().getIdmedico();
        }
        return null;
    }
 
    public String obtenerNombreMedico(ConsultaModel consulta) {
        if (consulta.getCita() != null
                && consulta.getCita().getMedico() != null
                && consulta.getCita().getMedico().getEmpleado() != null
                && consulta.getCita().getMedico().getEmpleado().getPersona() != null) {
            PersonaModel persona = consulta.getCita().getMedico().getEmpleado().getPersona();
            return construirNombreCompleto(persona);
        }
        return "Médico No Asignado";
    }
 
    private String construirNombreCompleto(PersonaModel persona) {
        String nombre = (persona.getPrimerNombre() != null ? persona.getPrimerNombre() : "") + " " +
                        (persona.getPrimerApellido() != null ? persona.getPrimerApellido() : "");
        return nombre.trim();
    }

}
