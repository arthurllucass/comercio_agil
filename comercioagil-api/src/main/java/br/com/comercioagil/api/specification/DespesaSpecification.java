package br.com.comercioagil.api.specification;

import br.com.comercioagil.api.dto.despesa.filter.DespesaFilterDTO;
import br.com.comercioagil.api.model.entity.Despesa;
import br.com.comercioagil.api.model.enums.PaymentStatus;
import java.time.LocalDate;
import org.springframework.data.jpa.domain.Specification;

public final class DespesaSpecification {

    private DespesaSpecification() {}

    public static Specification<Despesa> comFiltros(DespesaFilterDTO filtro) {
        return Specification.allOf(
                descricaoContem(filtro.descricao()),
                daCategoria(filtro.categoriaId()),
                aPartirDe(filtro.dataInicio()),
                ate(filtro.dataFim()),
                comStatusPagamento(filtro.statusPagamento()));
    }

    private static Specification<Despesa> descricaoContem(String descricao) {
        return (root, query, cb) -> descricao == null || descricao.isBlank()
                ? null
                : cb.like(
                        cb.lower(root.get("descricao")), "%" + descricao.trim().toLowerCase() + "%");
    }

    private static Specification<Despesa> daCategoria(Long categoriaId) {
        return (root, query, cb) ->
                categoriaId == null ? null : cb.equal(root.get("categoria").get("id"), categoriaId);
    }

    private static Specification<Despesa> aPartirDe(LocalDate dataInicio) {
        return (root, query, cb) ->
                dataInicio == null ? null : cb.greaterThanOrEqualTo(root.get("dataDespesa"), dataInicio);
    }

    private static Specification<Despesa> ate(LocalDate dataFim) {
        return (root, query, cb) -> dataFim == null ? null : cb.lessThanOrEqualTo(root.get("dataDespesa"), dataFim);
    }

    private static Specification<Despesa> comStatusPagamento(PaymentStatus statusPagamento) {
        return (root, query, cb) ->
                statusPagamento == null ? null : cb.equal(root.get("statusPagamento"), statusPagamento);
    }
}
