package br.com.comercioagil.api.dto.servico.request;

import br.com.comercioagil.api.model.enums.Status;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record UpdateServicoDTO(
        @NotBlank(message = "O nome é obrigatório")
        @Size(max = 100, message = "O nome deve ter no máximo 100 caracteres")
        String nome,

        @Size(max = 255, message = "A descrição deve ter no máximo 255 caracteres")
        String descricao,

        @NotNull(message = "O preço é obrigatório")
        @PositiveOrZero(message = "O preço não pode ser negativo")
        @Digits(
                integer = 10,
                fraction = 2,
                message = "O preço deve ter no máximo 10 dígitos inteiros e 2 casas decimais")
        BigDecimal preco,

        @NotNull(message = "A categoria é obrigatória") Long categoriaId,

        @NotNull(message = "O status é obrigatório") Status status) {}
