
package br.com.comercioagil.api.specification;

import br.com.comercioagil.api.dto.movimentacaoestoque.filter.MovimentacaoEstoqueFilterDTO;
import br.com.comercioagil.api.model.entity.MovimentacaoEstoque;
import org.springframework.data.jpa.domain.Specification;

public final class MovimentacaoEstoqueSpecification {

    private MovimentacaoEstoqueSpecification() {
    }

    public static Specification<MovimentacaoEstoque> comFiltros(
            MovimentacaoEstoqueFilterDTO filtro) {

        return Specification.allOf(
                comProduto(filtro.produtoId()),
                comTipo(filtro.tipo()),
                comUsuario(filtro.usuarioId()),
                dataInicial(filtro.dataInicio()),
                dataFinal(filtro.dataFim()));
    }

    private static Specification<MovimentacaoEstoque> comProduto(Long produtoId) {
        return (root, query, cb) -> {
            if (produtoId == null) {
                return null;
            }

            return cb.equal(root.get("produto").get("id"), produtoId);
        };
    }

    private static Specification<MovimentacaoEstoque> comTipo(
            br.com.comercioagil.api.model.enums.MovementType tipo) {

        return (root, query, cb) -> {
            if (tipo == null) {
                return null;
            }

            return cb.equal(root.get("tipo"), tipo);
        };
    }

    private static Specification<MovimentacaoEstoque> comUsuario(Long usuarioId) {
        return (root, query, cb) -> {
            if (usuarioId == null) {
                return null;
            }

            return cb.equal(root.get("usuario").get("id"), usuarioId);
        };
    }

    private static Specification<MovimentacaoEstoque> dataInicial(
            java.time.LocalDateTime dataInicio) {

        return (root, query, cb) -> {
            if (dataInicio == null) {
                return null;
            }

            return cb.greaterThanOrEqualTo(
                    root.get("dataMovimentacao"), dataInicio);
        };
    }

    private static Specification<MovimentacaoEstoque> dataFinal(
            java.time.LocalDateTime dataFim) {

        return (root, query, cb) -> {
            if (dataFim == null) {
                return null;
            }

            return cb.lessThanOrEqualTo(
                    root.get("dataMovimentacao"), dataFim);
        };
    }
}
