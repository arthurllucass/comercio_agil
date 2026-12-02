package br.com.comercioagil.api.dto.categoria.filter;

import br.com.comercioagil.api.model.enums.CategoryType;
import br.com.comercioagil.api.model.enums.Status;

public record CategoriaFilterDTO(
        String nome,
        CategoryType tipo,
        Status status) {

}
