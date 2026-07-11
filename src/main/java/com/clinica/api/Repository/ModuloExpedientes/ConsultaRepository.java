package com.clinica.api.Repository.ModuloExpedientes;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.clinica.api.Models.ModuloExpedientes.ConsultaModel;

@Repository
public interface  ConsultaRepository extends JpaRepository<ConsultaModel, UUID> {

    //Para el historial ordenado en una lista
    List<ConsultaModel> findByExpediente_IdexpedienteOrderByFechaDesc(UUID idExpediente);

    boolean existsByCita_Idcita(UUID idCita);

    //HU-19 OBTENER LA BANDEJA DE SEGUIMIENTOS PENDIENTES

    List<ConsultaModel> findBy_RequireSeguimiento_True_And_EstadoSeguimiento_OrderBy_FechaSeguimiento_Asc(String estado);

}
