package com.clinica.api.Services;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.clinica.api.DTO.HorarioBloqueDTO;
import com.clinica.api.DTO.MedicoAuthDTO;
import com.clinica.api.DTO.ObtenerMedicoDTO;
import com.clinica.api.Models.Enums.TurnoEnum;
import com.clinica.api.Models.EspecialidadModel;
import com.clinica.api.Models.MedicoModel;
import com.clinica.api.Repository.EspecialidadRepository;
import com.clinica.api.Repository.MedicoRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class MedicoServiceImpl implements MedicoService {
    
    private final MedicoRepository medicoRepository;
    private final EspecialidadRepository especialidadRepository;
    private final HorarioMedicoService horarioMedicoService; // 

    @Override
    @Transactional
    public List<ObtenerMedicoDTO> obtenerTodosLosMedicos() {
        List<MedicoModel> medicos = medicoRepository.findAll();

        return medicos.stream().map(medico -> {
            String nombreCompleto = medico.getEmpleado().getPersona().getPrimerNombre() + " " +
                                    medico.getEmpleado().getPersona().getPrimerApellido();
            
            // Nota: Como ahora los horarios son relacionales (muchos a uno), 
            // ya no puedes acceder a ellos directamente desde MedicoModel.
            // Si necesitas mostrarlos, deberías iterar sobre la lista de horarios del médico.
            String resumenHorario = "Configurable en gestión de horarios"; 
            
            return new ObtenerMedicoDTO(
                medico.getIdmedico(),
                nombreCompleto,
                medico.getEspecialidad().getNombreespecialidad(), 
                resumenHorario
            );
        }).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public MedicoAuthDTO obtenerPerfilMedicoAutenticado(String correo) {
        MedicoModel medico = medicoRepository.findByEmpleado_Usuario_CorreoInstitucional(correo)
                .orElseThrow(() -> new jakarta.persistence.EntityNotFoundException(
                        "No se encontró un perfil de médico asociado."
                ));

        String nombreCompleto = medico.getEmpleado().getPersona().getPrimerNombre() + " " +
                                medico.getEmpleado().getPersona().getPrimerApellido();

        return new MedicoAuthDTO(medico.getIdmedico(), nombreCompleto);
    }

    @Override
    @Transactional
    public void registrarMedicoAsociado(com.clinica.api.Models.EmpleadoModel empleado, UUID idEspecialidad, TurnoEnum turno) {
        
        EspecialidadModel especialidad = especialidadRepository.findById(idEspecialidad)
                .orElseThrow(() -> new jakarta.persistence.EntityNotFoundException("La especialidad no existe."));

        // 1. Crear y guardar el médico (sin los campos estáticos)
        MedicoModel nuevoMedico = new MedicoModel();
        nuevoMedico.setEmpleado(empleado);
        nuevoMedico.setEspecialidad(especialidad);
        
        MedicoModel medicoGuardado = medicoRepository.save(nuevoMedico);

        // 2.TRADUCCIÓN: Convertimos el TurnoEnum en bloques y delegamos al servicio experto
        List<HorarioBloqueDTO> bloques = generarPlantillaHorario(turno);
        horarioMedicoService.configurarCuadricula(medicoGuardado.getIdmedico(), bloques);
    }

    /**
     * Adaptador interno: Traduce un TurnoEnum a una configuración semanal.
     */
    private List<HorarioBloqueDTO> generarPlantillaHorario(TurnoEnum turno) {
        List<HorarioBloqueDTO> bloques = new ArrayList<>();
        LocalTime inicio, fin;

        switch (turno) {
            case MATUTINO -> { 
                inicio = LocalTime.of(7, 0); 
                fin = LocalTime.of(13, 0); 
            }
            case VESPERTINO -> { 
                inicio = LocalTime.of(13, 0); 
                fin = LocalTime.of(19, 0); 
            }
            case NOCTURNO -> { 
                inicio = LocalTime.of(19, 0); 
                fin = LocalTime.of(7, 0); // Cruce de media noche
            }
            default -> throw new IllegalArgumentException("Turno no reconocido: " + turno);
        }

        // Creamos bloques de Lunes a Viernes
        for (int i = 1; i <= 5; i++) {
            HorarioBloqueDTO dto = new HorarioBloqueDTO();
            dto.setDiaSemana(i);
            dto.setHoraInicio(inicio);
            dto.setHoraFin(fin);
            bloques.add(dto);
        }
        return bloques;
    }
}