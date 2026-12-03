
package br.com.comercioagil.api.dto.movimentacaoestoque.request;

import br.com.comercioagil.api.model.enums.MovementType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CreateMovimentacaoEstoqueDTO(

        @NotNull Long produtoId,

        Long fornecedorId,

        @NotNull MovementType tipo,

        @NotNull @Positive Integer quantidade

) {
}
