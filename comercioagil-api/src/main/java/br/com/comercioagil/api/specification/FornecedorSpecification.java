package br.com.comercioagil.api.specification;

import br.com.comercioagil.api.dto.fornecedor.filter.FornecedorFilterDTO;
import br.com.comercioagil.api.model.entity.Fornecedor;
import br.com.comercioagil.api.model.enums.Status;
import org.springframework.data.jpa.domain.Specification;

public final class FornecedorSpecification {

    private FornecedorSpecification() {}

    public static Specification<Fornecedor> comFiltros(FornecedorFilterDTO filtro) {
        return Specification.allOf(buscaContem(filtro.busca()), daUf(filtro.uf()), comStatus(filtro.status()));
    }

    private static Specification<Fornecedor> buscaContem(String busca) {
        return (root, query, cb) -> {
            if (busca == null || busca.isBlank()) {
                return null;
            }

            String termo = "%" + busca.trim().toLowerCase() + "%";
            String cnpj = busca.replaceAll("[^0-9A-Za-z]", "").toUpperCase();

            if (cnpj.isEmpty()) {
                return cb.like(cb.lower(root.get("razaoSocial")), termo);
            }

            return cb.or(
                    cb.like(cb.lower(root.get("razaoSocial")), termo), cb.like(root.get("cnpj"), "%" + cnpj + "%"));
        };
    }

    private static Specification<Fornecedor> daUf(String uf) {
        return (root, query, cb) -> uf == null || uf.isBlank()
                ? null
                : cb.equal(root.get("uf"), uf.trim().toUpperCase());
    }

    private static Specification<Fornecedor> comStatus(Status status) {
        return (root, query, cb) -> status == null ? null : cb.equal(root.get("status"), status);
    }
}
