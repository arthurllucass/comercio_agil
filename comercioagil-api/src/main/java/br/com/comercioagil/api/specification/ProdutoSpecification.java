package br.com.comercioagil.api.specification;

import br.com.comercioagil.api.dto.produto.filter.ProdutoFilterDTO;
import br.com.comercioagil.api.model.entity.Produto;
import br.com.comercioagil.api.model.enums.Status;
import org.springframework.data.jpa.domain.Specification;

public final class ProdutoSpecification {

    private ProdutoSpecification() {}

    public static Specification<Produto> comFiltros(ProdutoFilterDTO filtro) {
        return Specification.allOf(
                nomeContem(filtro.nome()), daCategoria(filtro.categoriaId()), comStatus(filtro.status()));
    }

    private static Specification<Produto> nomeContem(String nome) {
        return (root, query, cb) -> nome == null || nome.isBlank()
                ? null
                : cb.like(cb.lower(root.get("nome")), "%" + nome.toLowerCase() + "%");
    }

    private static Specification<Produto> daCategoria(Long categoriaId) {
        return (root, query, cb) ->
                categoriaId == null ? null : cb.equal(root.get("categoria").get("id"), categoriaId);
    }

    private static Specification<Produto> comStatus(Status status) {
        return (root, query, cb) -> status == null ? null : cb.equal(root.get("status"), status);
    }
}
