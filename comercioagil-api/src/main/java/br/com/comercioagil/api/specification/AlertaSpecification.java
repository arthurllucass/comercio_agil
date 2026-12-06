package br.com.comercioagil.api.specification;

import br.com.comercioagil.api.dto.alerta.filter.AlertaFilterDTO;
import br.com.comercioagil.api.model.entity.Alerta;
import br.com.comercioagil.api.model.enums.Status;
import org.springframework.data.jpa.domain.Specification;

public final class AlertaSpecification {

    private AlertaSpecification() {}

    public static Specification<Alerta> comFiltros(AlertaFilterDTO filtro) {
        return Specification.allOf(comStatus(filtro.status()), comVisualizado(filtro.visualizado()));
    }

    private static Specification<Alerta> comStatus(Status status) {
        return (root, query, cb) -> status == null ? null : cb.equal(root.get("status"), status);
    }

    private static Specification<Alerta> comVisualizado(Boolean visualizado) {
        return (root, query, cb) -> visualizado == null ? null : cb.equal(root.get("visualizado"), visualizado);
    }
}
