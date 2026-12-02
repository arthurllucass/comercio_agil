package br.com.comercioagil.api.dto.categoria.response;

import br.com.comercioagil.api.model.enums.CategoryType;
import br.com.comercioagil.api.model.enums.Status;

public record CategoriaResponseDTO(
        Long id,
        String nome,
        String descricao,
        CategoryType tipo,
        Status status) {
}