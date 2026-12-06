package br.com.comercioagil.api.repository;

import br.com.comercioagil.api.model.entity.Alerta;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface AlertaRepository extends JpaRepository<Alerta, Long>, JpaSpecificationExecutor<Alerta> {

    @Override
    @EntityGraph(attributePaths = "produto")
    Page<Alerta> findAll(Specification<Alerta> specification, Pageable pageable);
}
