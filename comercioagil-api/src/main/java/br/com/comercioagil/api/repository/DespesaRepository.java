package br.com.comercioagil.api.repository;

import br.com.comercioagil.api.model.entity.Despesa;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface DespesaRepository extends JpaRepository<Despesa, Long>, JpaSpecificationExecutor<Despesa> {

    @Override
    @EntityGraph(attributePaths = {"categoria", "usuario"})
    Page<Despesa> findAll(Specification<Despesa> specification, Pageable pageable);
}
