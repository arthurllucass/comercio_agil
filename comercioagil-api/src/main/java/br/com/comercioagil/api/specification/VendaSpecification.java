package br.com.comercioagil.api.specification;

import br.com.comercioagil.api.dto.venda.filter.VendaFilterDTO;
import br.com.comercioagil.api.model.entity.Venda;
import br.com.comercioagil.api.model.enums.PaymentStatus;
import br.com.comercioagil.api.model.enums.SaleStatus;
import java.time.LocalDate;
import org.springframework.data.jpa.domain.Specification;

public final class VendaSpecification {

    private VendaSpecification() {}

    public static Specification<Venda> comFiltros(VendaFilterDTO filtro) {
        return Specification.allOf(
                dataInicial(filtro.dataInicio()),
                dataFinal(filtro.dataFim()),
                doCliente(filtro.clienteId()),
                comStatus(filtro.status()),
                comStatusPagamento(filtro.statusPagamento()),
                doUsuario(filtro.usuarioId()));
    }

    private static Specification<Venda> dataInicial(LocalDate dataInicio) {
        return (root, query, cb) ->
                dataInicio == null ? null : cb.greaterThanOrEqualTo(root.get("dataVenda"), dataInicio.atStartOfDay());
    }

    private static Specification<Venda> dataFinal(LocalDate dataFim) {
        return (root, query, cb) -> dataFim == null
                ? null
                : cb.lessThan(root.get("dataVenda"), dataFim.plusDays(1).atStartOfDay());
    }

    private static Specification<Venda> doCliente(Long clienteId) {
        return (root, query, cb) ->
                clienteId == null ? null : cb.equal(root.get("cliente").get("id"), clienteId);
    }

    private static Specification<Venda> comStatus(SaleStatus status) {
        return (root, query, cb) -> status == null ? null : cb.equal(root.get("status"), status);
    }

    private static Specification<Venda> comStatusPagamento(PaymentStatus statusPagamento) {
        return (root, query, cb) ->
                statusPagamento == null ? null : cb.equal(root.get("statusPagamento"), statusPagamento);
    }

    private static Specification<Venda> doUsuario(Long usuarioId) {
        return (root, query, cb) ->
                usuarioId == null ? null : cb.equal(root.get("usuario").get("id"), usuarioId);
    }
}
