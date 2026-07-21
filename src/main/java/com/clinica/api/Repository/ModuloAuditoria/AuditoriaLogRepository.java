package com.clinica.api.Repository.ModuloAuditoria;

 
import com.clinica.api.Models.ModuloAuditoria.AuditoriaLogModel;
import java.util.UUID;


// en lugar de usar JPA con todos los metodos
// se usa este para tener mas control y seguridad sobre el log

public interface AuditoriaLogRepository extends AuditoriaLogSerializableRepository<AuditoriaLogModel, UUID> {

}
