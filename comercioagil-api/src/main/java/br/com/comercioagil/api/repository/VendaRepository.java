package br.com.comercioagil.api.repository;

import br.com.comercioagil.api.model.entity.Venda;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface VendaRepository extends JpaRepository<Venda, Long>, JpaSpecificationExecutor<Venda> {

    @Override
    @EntityGraph(attributePaths = {"cliente", "usuario"})
    Page<Venda> findAll(Specification<Venda> spec, Pageable pageable);

    @Override
    @EntityGraph(attributePaths = {"cliente", "usuario", "itens", "itens.produto", "itens.servico"})
    Optional<Venda> findById(Long id);
}
