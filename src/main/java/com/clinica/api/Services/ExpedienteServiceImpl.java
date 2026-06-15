package com.clinica.api.Services;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.clinica.api.DTO.ExpedienteDTO;
import com.clinica.api.Models.EstudiantesModel;
import com.clinica.api.Models.ExpedienteModel;
import com.clinica.api.Repository.EstudianteRepository;
import com.clinica.api.Repository.ExpedienteRepository;
import com.clinica.api.Repository.TiposDeSangreRepository;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor

public class ExpedienteServiceImpl implements ExpedienteService{

    private final ExpedienteRepository expedienteRepository;
    private final EstudianteRepository estudianteRepository;
    private final TiposDeSangreRepository tipoSangreRepository;

    @Override
    @Transactional
    public ExpedienteModel registrarExpediente(ExpedienteDTO dto) {
        
        // 1. Validar que el estudiante exista en la base de datos
        EstudiantesModel estudiante = estudianteRepository.findByNoCuenta(dto.getNumeroCuenta())
                .orElseThrow(() -> new EntityNotFoundException("No se encontró ningún estudiante con el número de cuenta proporcionado."));

        // 2. Aplicar regla de negocio: Evitar expedientes duplicados (1:1)
        if (expedienteRepository.existsByEstudianteIdestudiante(estudiante.getIdestudiante())) {
            throw new IllegalStateException("Operación rechazada: El estudiante ya posee un expediente médico activo.");
        }

        // 3. Validar tipo de sangre
        var tipoSangre = tipoSangreRepository.findById(dto.getIdTipoSangre())
                .orElseThrow(() -> new EntityNotFoundException("El tipo de sangre seleccionado no es válido."));

        // 4. Mapear y guardar
        ExpedienteModel nuevoExpediente = new ExpedienteModel();
        nuevoExpediente.setEstudiante(estudiante);
        nuevoExpediente.setTipoSangre(tipoSangre);
        nuevoExpediente.setAlergias(dto.getAlergias());

        return expedienteRepository.save(nuevoExpediente);
    }

    @Override
    public ExpedienteModel buscarPorCuenta(String numeroCuenta) {
        return expedienteRepository.findByEstudianteNumeroCuenta(numeroCuenta)
                .orElseThrow(() -> new EntityNotFoundException("No se encontró ningún expediente médico asociado a esta cuenta."));
    }

    @Override
    public List<ExpedienteModel> buscarPorNombre(String terminoBusqueda) {
        
        // Pasamos el "terminoBusqueda" dos veces para que JPA lo aplique al Nombre OR al Apellido
        List<ExpedienteModel> resultados = expedienteRepository
            .findByEstudiante_Usuario_Persona_PrimernombreContainingIgnoreCaseOrEstudiante_Usuario_Persona_PrimerapellidoContainingIgnoreCase(terminoBusqueda, terminoBusqueda);
        
        if (resultados.isEmpty()) {
            throw new EntityNotFoundException("No se encontraron expedientes que coincidan con la búsqueda.");
        }
        
        return resultados;
    }
}
