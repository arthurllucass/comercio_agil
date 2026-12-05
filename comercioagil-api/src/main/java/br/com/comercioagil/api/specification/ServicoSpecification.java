package br.com.comercioagil.api.specification;

import br.com.comercioagil.api.dto.servico.filter.ServicoFilterDTO;
import br.com.comercioagil.api.model.entity.Servico;
import br.com.comercioagil.api.model.enums.Status;
import org.springframework.data.jpa.domain.Specification;

public final class ServicoSpecification {

    private ServicoSpecification() {}

    public static Specification<Servico> comFiltros(ServicoFilterDTO filtro) {
        return Specification.allOf(
                nomeContem(filtro.nome()), daCategoria(filtro.categoriaId()), comStatus(filtro.status()));
    }

    private static Specification<Servico> nomeContem(String nome) {
        return (root, query, cb) -> nome == null || nome.isBlank()
                ? null
                : cb.like(cb.lower(root.get("nome")), "%" + nome.trim().toLowerCase() + "%");
    }

    private static Specification<Servico> daCategoria(Long categoriaId) {
        return (root, query, cb) ->
                categoriaId == null ? null : cb.equal(root.get("categoria").get("id"), categoriaId);
    }

    private static Specification<Servico> comStatus(Status status) {
        return (root, query, cb) -> status == null ? null : cb.equal(root.get("status"), status);
    }
}
