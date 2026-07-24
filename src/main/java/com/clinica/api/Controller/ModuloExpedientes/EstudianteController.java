package com.clinica.api.Controller.ModuloExpedientes;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;

import com.clinica.api.DTO.ModuloExpedientes.EstudianteAuthDTO;
import com.clinica.api.Models.ModuloExpedientes.EstudiantesModel;
import com.clinica.api.Models.ModuloExpedientes.ExpedienteModel;
import com.clinica.api.Repository.ModuloExpedientes.EstudianteRepository;
import com.clinica.api.Repository.ModuloExpedientes.ExpedienteRepository;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/estudiantes")
@RequiredArgsConstructor
public class EstudianteController {
    private final EstudianteRepository estudianteRepository;
    private final ExpedienteRepository expedienteRepository;

    @GetMapping("/buscar/{noCuenta}")
    public ResponseEntity<EstudiantesModel> buscarPorCuenta(@PathVariable String noCuenta) {
        EstudiantesModel estudiante = estudianteRepository.findByNoCuenta(noCuenta)
                .orElseThrow(() -> new EntityNotFoundException("No se encontró estudiante con esa cuenta."));
        return ResponseEntity.ok(estudiante);
    }
    @GetMapping("/me")
    public ResponseEntity<?> obtenerMiPerfilEstudiante(Principal principal) {
        try {
            String correoUsuario = principal.getName();

            EstudiantesModel estudiante = estudianteRepository.findByUsuario_CorreoInstitucional(correoUsuario)
                    .orElseThrow(() -> new EntityNotFoundException(
                            "No se encontró un perfil de estudiante asociado a este usuario."));

            ExpedienteModel expediente = expedienteRepository.findByEstudiante_Idestudiante(estudiante.getIdestudiante());

            String nombreCompleto = estudiante.getPersona().getPrimerNombre() + " "
                    + estudiante.getPersona().getPrimerApellido();

            EstudianteAuthDTO miPerfil = new EstudianteAuthDTO(
                    estudiante.getIdestudiante(),
                    expediente != null ? expediente.getIdexpediente() : null,
                    nombreCompleto,
                    estudiante.getNoCuenta());

            return ResponseEntity.ok(miPerfil);

        } catch (EntityNotFoundException e) {
            // Si el token es válido pero pertenece a un recepcionista/admin/médico, 404
            return new ResponseEntity<>(e.getMessage(), HttpStatus.NOT_FOUND);
        }
    }
}