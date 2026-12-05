package br.com.comercioagil.api.specification;

import br.com.comercioagil.api.dto.movimentacaoestoque.filter.MovimentacaoEstoqueFilterDTO;
import br.com.comercioagil.api.model.entity.MovimentacaoEstoque;
import br.com.comercioagil.api.model.enums.MovementType;
import java.time.LocalDate;
import org.springframework.data.jpa.domain.Specification;

public final class MovimentacaoEstoqueSpecification {

    private MovimentacaoEstoqueSpecification() {}

    public static Specification<MovimentacaoEstoque> comFiltros(MovimentacaoEstoqueFilterDTO filtro) {
        return Specification.allOf(
                comProduto(filtro.produtoId()),
                comTipo(filtro.tipo()),
                comUsuario(filtro.usuarioId()),
                dataInicial(filtro.dataInicio()),
                dataFinal(filtro.dataFim()));
    }

    private static Specification<MovimentacaoEstoque> comProduto(Long produtoId) {
        return (root, query, cb) ->
                produtoId == null ? null : cb.equal(root.get("produto").get("id"), produtoId);
    }

    private static Specification<MovimentacaoEstoque> comTipo(MovementType tipo) {
        return (root, query, cb) -> tipo == null ? null : cb.equal(root.get("tipo"), tipo);
    }

    private static Specification<MovimentacaoEstoque> comUsuario(Long usuarioId) {
        return (root, query, cb) ->
                usuarioId == null ? null : cb.equal(root.get("usuario").get("id"), usuarioId);
    }

    private static Specification<MovimentacaoEstoque> dataInicial(LocalDate dataInicio) {
        return (root, query, cb) -> dataInicio == null
                ? null
                : cb.greaterThanOrEqualTo(root.get("dataMovimentacao"), dataInicio.atStartOfDay());
    }

    private static Specification<MovimentacaoEstoque> dataFinal(LocalDate dataFim) {
        return (root, query, cb) -> dataFim == null
                ? null
                : cb.lessThan(root.get("dataMovimentacao"), dataFim.plusDays(1).atStartOfDay());
    }
}
