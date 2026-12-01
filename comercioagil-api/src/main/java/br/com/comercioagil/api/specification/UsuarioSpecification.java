package br.com.comercioagil.api.specification;

import br.com.comercioagil.api.dto.usuario.filter.UsuarioFilterDTO;
import br.com.comercioagil.api.model.entity.Usuario;
import br.com.comercioagil.api.model.enums.Status;
import br.com.comercioagil.api.model.enums.UserRole;
import org.springframework.data.jpa.domain.Specification;

public final class UsuarioSpecification {

    private UsuarioSpecification() {}

    public static Specification<Usuario> comFiltros(UsuarioFilterDTO filtro) {
        return Specification.allOf(buscaContem(filtro.busca()), comRole(filtro.role()), comStatus(filtro.status()));
    }

    private static Specification<Usuario> buscaContem(String busca) {
        return (root, query, cb) -> {
            if (busca == null || busca.isBlank()) {
                return null;
            }

            String termo = "%" + busca.trim().toLowerCase() + "%";

            return cb.or(
                    cb.like(cb.lower(root.get("nome")), termo),
                    cb.like(cb.lower(root.get("email")), termo),
                    cb.like(root.get("cpf"), termo));
        };
    }

    private static Specification<Usuario> comRole(UserRole role) {
        return (root, query, cb) -> role == null ? null : cb.equal(root.get("role"), role);
    }

    private static Specification<Usuario> comStatus(Status status) {
        return (root, query, cb) -> status == null ? null : cb.equal(root.get("status"), status);
    }
}
