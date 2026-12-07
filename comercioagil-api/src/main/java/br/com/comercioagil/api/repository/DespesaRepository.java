package br.com.comercioagil.api.repository;

import br.com.comercioagil.api.model.entity.Despesa;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface DespesaRepository extends JpaRepository<Despesa, Long>, JpaSpecificationExecutor<Despesa> {

    @Override
    @EntityGraph(attributePaths = {"categoria", "usuario"})
    Page<Despesa> findAll(Specification<Despesa> specification, Pageable pageable);

    @Query(value = """
            select coalesce(sum(valor), 0)
            from vw_despesas_periodo
            where data_despesa between :inicio and :fim
            """, nativeQuery = true)
    BigDecimal somarDespesas(@Param("inicio") LocalDate inicio, @Param("fim") LocalDate fim);

    boolean existsByCategoriaId(Long categoriaId);
}
