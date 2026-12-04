package br.com.comercioagil.api.specification;

import br.com.comercioagil.api.dto.cliente.filter.ClienteFilterDTO;
import br.com.comercioagil.api.model.entity.Cliente;
import br.com.comercioagil.api.model.enums.ClientType;
import br.com.comercioagil.api.model.enums.Status;
import org.springframework.data.jpa.domain.Specification;

public final class ClienteSpecification {

    private ClienteSpecification() {}

    public static Specification<Cliente> comFiltros(ClienteFilterDTO filtro) {
        return Specification.allOf(buscaContem(filtro.busca()), comTipo(filtro.tipo()), comStatus(filtro.status()));
    }

    private static Specification<Cliente> buscaContem(String busca) {
        return (root, query, cb) -> {
            if (busca == null || busca.isBlank()) {
                return null;
            }

            String termo = "%" + busca.trim().toLowerCase() + "%";
            String documento = busca.replaceAll("[^0-9A-Za-z]", "").toUpperCase();

            if (documento.isEmpty()) {
                return cb.like(cb.lower(root.get("nome")), termo);
            }

            return cb.or(
                    cb.like(cb.lower(root.get("nome")), termo), cb.like(root.get("documento"), "%" + documento + "%"));
        };
    }

    private static Specification<Cliente> comTipo(ClientType tipo) {
        return (root, query, cb) -> tipo == null ? null : cb.equal(root.get("tipo"), tipo);
    }

    private static Specification<Cliente> comStatus(Status status) {
        return (root, query, cb) -> status == null ? null : cb.equal(root.get("status"), status);
    }
}
