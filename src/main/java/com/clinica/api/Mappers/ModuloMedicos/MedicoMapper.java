package com.clinica.api.Mappers.ModuloMedicos;

import org.springframework.stereotype.Component;

import com.clinica.api.Models.ModuloMedicos.MedicoModel;

@Component
public class MedicoMapper {

    /**
     * Centraliza la lógica de cómo se construye el nombre completo de un médico.
     * Si en el futuro piden agregar "Dr. " o el segundo apellido, 
     * SE CAMBIA ÚNICAMENTE AQUÍ.
     */
    public String obtenerNombreCompleto(MedicoModel medico) {
        if (medico.getEmpleado() != null && medico.getEmpleado().getPersona() != null) {
            String primerNombre = medico.getEmpleado().getPersona().getPrimerNombre();
            String primerApellido = medico.getEmpleado().getPersona().getPrimerApellido();
            
            return primerNombre + " " + primerApellido;
        }
        return "Nombre no registrado"; // Evita NullPointerExceptions si la BD tiene datos incompletos
    }
}
