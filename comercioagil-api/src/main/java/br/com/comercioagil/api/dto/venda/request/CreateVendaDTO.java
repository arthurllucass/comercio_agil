package br.com.comercioagil.api.dto.venda.request;

import br.com.comercioagil.api.model.enums.PaymentStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record CreateVendaDTO(
        @NotNull(message = "Selecione o cliente da venda") Long clienteId,

        @NotNull(message = "A situação do pagamento é obrigatória")
        PaymentStatus statusPagamento,

        @NotEmpty(message = "Adicione ao menos um item à venda")
        List<@NotNull(message = "O item da venda é obrigatório") @Valid CreateItemVendaDTO> itens) {}
