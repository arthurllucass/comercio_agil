package br.com.comercioagil.api.specification;

import br.com.comercioagil.api.dto.cliente.filter.ClienteFilterDTO;
import br.com.comercioagil.api.model.entity.Cliente;
import br.com.comercioagil.api.model.enums.ClientType;
import br.com.comercioagil.api.model.enums.Status;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Expression;
import java.text.Normalizer;
import org.springframework.data.jpa.domain.Specification;

public final class ClienteSpecification {

    private static final String COM_ACENTO = "áàâãäéèêëíìîïóòôõöúùûüçñ";
    private static final String SEM_ACENTO = "aaaaaeeeeiiiiooooouuuucn";

    private ClienteSpecification() {}

    public static Specification<Cliente> comFiltros(ClienteFilterDTO filtro) {
        return Specification.allOf(buscaContem(filtro.busca()), comTipo(filtro.tipo()), comStatus(filtro.status()));
    }

    private static Specification<Cliente> buscaContem(String busca) {
        return (root, query, cb) -> {
            if (busca == null || busca.isBlank()) {
                return null;
            }

            String termo = "%" + semAcento(busca.trim().toLowerCase()) + "%";
            String documento = busca.replaceAll("[^0-9A-Za-z]", "").toUpperCase();

            Expression<String> nome = nomeSemAcento(cb, root.get("nome"));

            if (documento.isEmpty()) {
                return cb.like(nome, termo);
            }

            return cb.or(cb.like(nome, termo), cb.like(root.get("documento"), "%" + documento + "%"));
        };
    }

    private static Expression<String> nomeSemAcento(CriteriaBuilder cb, Expression<String> nome) {
        return cb.function("translate", String.class, cb.lower(nome), cb.literal(COM_ACENTO), cb.literal(SEM_ACENTO));
    }

    private static String semAcento(String texto) {
        return Normalizer.normalize(texto, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
    }

    private static Specification<Cliente> comTipo(ClientType tipo) {
        return (root, query, cb) -> tipo == null ? null : cb.equal(root.get("tipo"), tipo);
    }

    private static Specification<Cliente> comStatus(Status status) {
        return (root, query, cb) -> status == null ? null : cb.equal(root.get("status"), status);
    }
}
