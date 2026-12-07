package br.com.comercioagil.api.repository;

import br.com.comercioagil.api.model.entity.Alerta;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.query.Procedure;
import org.springframework.data.repository.query.Param;

public interface AlertaRepository extends JpaRepository<Alerta, Long>, JpaSpecificationExecutor<Alerta> {

    @Override
    @EntityGraph(attributePaths = "produto")
    Page<Alerta> findAll(Specification<Alerta> specification, Pageable pageable);

    void deleteByProdutoId(Long produtoId);

    @Procedure(procedureName = "gerar_alertas_reposicao")
    void gerarAlertasReposicao(@Param("p_produto_id") Long produtoId);
}
