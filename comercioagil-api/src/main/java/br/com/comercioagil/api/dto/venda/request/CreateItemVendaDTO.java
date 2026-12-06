package br.com.comercioagil.api.dto.venda.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CreateItemVendaDTO(
        Long produtoId,
        Long servicoId,

        @NotNull(message = "A quantidade é obrigatória") @Positive(message = "A quantidade deve ser maior que zero")
        Integer quantidade) {}
