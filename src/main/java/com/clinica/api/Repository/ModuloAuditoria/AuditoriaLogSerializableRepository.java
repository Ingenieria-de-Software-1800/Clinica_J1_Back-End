package com.clinica.api.Repository.ModuloAuditoria;

import java.io.Serializable;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.NoRepositoryBean;
import org.springframework.data.repository.Repository;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

//Aqui le quitamos el CRUD del JPA ya que solo necesita Create y Read que quita el metodo delete (no puede borrar logs)
//Seguridad adicional immutable para Log
@NoRepositoryBean
public interface AuditoriaLogSerializableRepository<T, ID extends Serializable> 
    extends Repository<T, ID>, JpaSpecificationExecutor<T> {

        T save(T entity);
        Optional<T> findById(ID id);

        List<T> findAll();

        Page<T> findAll(Pageable pageable);

        List<T> findAll(Specification<T> spec);

        Page<T> findAll(Specification<T> spec, Pageable pageable);

        long count();
}
