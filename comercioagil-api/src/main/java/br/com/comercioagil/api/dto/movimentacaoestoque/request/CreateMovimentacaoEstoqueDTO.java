package br.com.comercioagil.api.dto.movimentacaoestoque.request;

import br.com.comercioagil.api.model.enums.MovementType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CreateMovimentacaoEstoqueDTO(
        @NotNull(message = "O produto é obrigatório") Long produtoId,
        Long fornecedorId,

        @NotNull(message = "O tipo da movimentação é obrigatório")
        MovementType tipo,

        @NotNull(message = "A quantidade é obrigatória") @Positive(message = "A quantidade deve ser maior que zero")
        Integer quantidade) {}
