package br.com.comercioagil.api.repository;

import br.com.comercioagil.api.model.entity.Venda;
import br.com.comercioagil.api.model.enums.SaleStatus;
import br.com.comercioagil.api.model.record.ValorVendidoProduto;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface VendaRepository extends JpaRepository<Venda, Long>, JpaSpecificationExecutor<Venda> {

    @Override
    @EntityGraph(attributePaths = {"cliente", "usuario"})
    Page<Venda> findAll(Specification<Venda> spec, Pageable pageable);

    @Override
    @EntityGraph(attributePaths = {"cliente", "usuario", "itens", "itens.produto", "itens.servico"})
    Optional<Venda> findById(Long id);

    @Query("""
            select new br.com.comercioagil.api.model.record.ValorVendidoProduto(
                p.id, p.nome, sum(i.quantidade), sum(i.quantidade * i.precoUnitario))
            from ItemVenda i
            join i.venda v
            join i.produto p
            where v.status = :status
              and v.dataVenda >= :inicio
              and v.dataVenda < :fim
            group by p.id, p.nome
            having sum(i.quantidade * i.precoUnitario) > 0
            order by sum(i.quantidade * i.precoUnitario) desc, p.nome asc, p.id asc
            """)
    List<ValorVendidoProduto> somarValorVendidoPorProduto(
            @Param("status") SaleStatus status, @Param("inicio") LocalDateTime inicio, @Param("fim") LocalDateTime fim);
}
