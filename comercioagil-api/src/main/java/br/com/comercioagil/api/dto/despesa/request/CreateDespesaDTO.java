package br.com.comercioagil.api.dto.despesa.request;

import br.com.comercioagil.api.model.enums.PaymentStatus;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;

public record CreateDespesaDTO(
        @NotBlank(message = "A descrição é obrigatória")
        @Size(max = 1000, message = "A descrição deve ter no máximo 1000 caracteres")
        String descricao,

        @NotNull(message = "O valor é obrigatório")
        @Positive(message = "O valor deve ser maior que zero")
        @Digits(
                integer = 10,
                fraction = 2,
                message = "O valor deve ter no máximo 10 dígitos inteiros e 2 casas decimais")
        BigDecimal valor,

        @NotNull(message = "A data da despesa é obrigatória")
        LocalDate dataDespesa,

        LocalDate dataPagamento,

        @NotNull(message = "A situação do pagamento é obrigatória")
        PaymentStatus statusPagamento,

        @NotNull(message = "A categoria é obrigatória") Long categoriaId) {}
