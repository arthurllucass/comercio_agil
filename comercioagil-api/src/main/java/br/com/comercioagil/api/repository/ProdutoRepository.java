package br.com.comercioagil.api.repository;

import br.com.comercioagil.api.dto.painelgerencial.response.ProdutoEstoqueBaixoResponseDTO;
import br.com.comercioagil.api.model.entity.Produto;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

public interface ProdutoRepository extends JpaRepository<Produto, Long>, JpaSpecificationExecutor<Produto> {

    @Query(value = """
            select produto_id, nome, quantidade_estoque, estoque_minimo
            from vw_estoque_abaixo_minimo
            order by nome asc, produto_id asc
            """, nativeQuery = true)
    List<ProdutoEstoqueBaixoResponseDTO> buscarEstoqueBaixo();

    boolean existsByNomeIgnoreCase(String nome);

    boolean existsByNomeIgnoreCaseAndIdNot(String nome, Long id);

    boolean existsByCategoriaId(Long categoriaId);
}
