package com.clinica.api.Services.ModuloMedicos;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.clinica.api.DTO.ModuloMedicos.HorarioBloqueDTO;
import com.clinica.api.DTO.ModuloMedicos.MedicoAuthDTO;
import com.clinica.api.DTO.ModuloMedicos.ObtenerMedicoDTO;
import com.clinica.api.Mappers.ModuloMedicos.MedicoMapper; // ← NUEVO IMPORT DEL MAPPER
import com.clinica.api.Mappers.ModuloMedicos.TurnoHorarioMapper;
import com.clinica.api.Models.Enums.TurnoEnum;
import com.clinica.api.Models.ModuloMedicos.MedicoModel;
import com.clinica.api.Models.ModuloUsuarios.EmpleadoModel;
import com.clinica.api.Models.ModuloUsuarios.EspecialidadModel;
import com.clinica.api.Repository.ModuloMedicos.MedicoRepository;
import com.clinica.api.Repository.ModuloUsuarios.EspecialidadRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

/**
 * Responsabilidad: orquestar los casos de uso del módulo de médicos.
 * Este servicio NO contiene lógica de mapping ni de conversión de datos;
 * delega esas responsabilidades a componentes especializados.
 */
@Service
@RequiredArgsConstructor
public class MedicoServiceImpl implements MedicoService {

    private final MedicoRepository medicoRepository;
    private final EspecialidadRepository especialidadRepository;
    private final HorarioMedicoService horarioMedicoService;
    
    private final TurnoHorarioMapper turnoHorarioMapper; 
    private final MedicoMapper medicoMapper;

    @Override
    @Transactional
    public List<ObtenerMedicoDTO> obtenerTodosLosMedicos() {
        List<MedicoModel> medicos = medicoRepository.findAllWithDetails();

        return medicos.stream().map(medico -> {
            
            String nombreCompleto = medicoMapper.obtenerNombreCompleto(medico);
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
                        "No se encontró un perfil de médico asociado."));

        String nombreCompleto = medicoMapper.obtenerNombreCompleto(medico);

        return new MedicoAuthDTO(medico.getIdmedico(), nombreCompleto);
    }

    @Override
    @Transactional
    public void registrarMedicoAsociado(EmpleadoModel empleado, UUID idEspecialidad, TurnoEnum turno) {
        EspecialidadModel especialidad = especialidadRepository.findById(idEspecialidad)
                .orElseThrow(() -> new jakarta.persistence.EntityNotFoundException("La especialidad no existe."));

        MedicoModel nuevoMedico = new MedicoModel();
        nuevoMedico.setEmpleado(empleado);
        nuevoMedico.setEspecialidad(especialidad);

        MedicoModel medicoGuardado = medicoRepository.save(nuevoMedico);

        //El servicio ya no sabe "cómo se construye un bloque".
        // Delega la conversión al componente experto y recibe el resultado listo.
        List<HorarioBloqueDTO> bloques = turnoHorarioMapper.convertirTurnoABloques(turno);
        horarioMedicoService.configurarCuadricula(medicoGuardado.getIdmedico(), bloques);
    }
}