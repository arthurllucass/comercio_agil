package br.com.comercioagil.api.dto.categoria.request;

import br.com.comercioagil.api.model.enums.CategoryType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateCategoriaDTO(
        @NotBlank(message = "O nome da Categoria não pode ser vazio")
        @Size(max = 255, message = "o nome não pode ultrapassar 255 caracteres")
        String nome,

        @Size(max = 255 , message = "A descrição deve ter no máximo 255 caracteres")
        String descricao,

        @NotNull(message = "O tipo da categoria é obrigatorio")
        CategoryType tipo) {

}
