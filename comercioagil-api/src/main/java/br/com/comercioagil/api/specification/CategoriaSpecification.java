package br.com.comercioagil.api.specification;

import br.com.comercioagil.api.dto.categoria.filter.CategoriaFilterDTO;
import br.com.comercioagil.api.model.entity.Categoria;
import br.com.comercioagil.api.model.enums.CategoryType;
import br.com.comercioagil.api.model.enums.Status;

import org.springframework.data.jpa.domain.Specification;

public final class CategoriaSpecification {

    private CategoriaSpecification() {
    }

    public static Specification<Categoria> comFiltros(CategoriaFilterDTO filtro) {
        return Specification.allOf(
                nomeContem(filtro.nome()),
                comTipo(filtro.tipo()),
                comStatus(filtro.status()));
    }

    private static Specification<Categoria> nomeContem(String nome) {
        return (root, query, cb) -> {
            if (nome == null || nome.isBlank()) {
                return null;
            }

            return cb.like(
                    cb.lower(root.get("nome")),
                    "%" + nome.toLowerCase() + "%");
        };
    }

    private static Specification<Categoria> comTipo(CategoryType tipo) {
        return (root, query, cb) -> {
            if (tipo == null) {
                return null;
            }

            return cb.equal(root.get("tipo"), tipo);
        };
    }

    private static Specification<Categoria> comStatus(Status status) {
        return (root, query, cb) -> {
            if (status == null) {
                return null;
            }

            return cb.equal(root.get("status"), status);
        };
    }

}
