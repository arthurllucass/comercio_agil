package br.com.comercioagil.api.dto.venda.request;

import br.com.comercioagil.api.model.enums.PaymentStatus;
import jakarta.validation.constraints.NotNull;

public record UpdatePagamentoVendaDTO(
        @NotNull(message = "A situação do pagamento é obrigatória")
        PaymentStatus statusPagamento) {}
