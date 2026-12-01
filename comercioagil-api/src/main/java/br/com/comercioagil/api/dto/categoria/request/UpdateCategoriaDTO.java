package br.com.comercioagil.api.dto.categoria.request;

import br.com.comercioagil.api.model.enums.Status;
import br.com.comercioagil.api.model.enums.CategoryType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpdateCategoriaDTO(
        @NotBlank(message = "O nome é obrigatório") @Size(max = 255) String nome,

        @NotBlank(message = "Campo descrição obrigatorio") @Size(max = 255) String descricao,

        @NotNull(message = "O tipo da categorioa é obrigatorio") CategoryType tipo,

        @NotNull(message = "O status da categoria é obrigatório") Status status

) {

}
