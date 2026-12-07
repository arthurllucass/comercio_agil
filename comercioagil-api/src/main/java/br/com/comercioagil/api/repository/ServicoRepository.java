package br.com.comercioagil.api.repository;

import br.com.comercioagil.api.model.entity.Servico;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ServicoRepository extends JpaRepository<Servico, Long>, JpaSpecificationExecutor<Servico> {

    @Override
    @EntityGraph(attributePaths = "categoria")
    Page<Servico> findAll(Specification<Servico> spec, Pageable pageable);

    boolean existsByCategoriaId(Long categoriaId);
}
