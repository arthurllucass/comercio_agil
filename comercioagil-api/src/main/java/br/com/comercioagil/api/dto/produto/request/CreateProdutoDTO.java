package br.com.comercioagil.api.dto.produto.request;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record CreateProdutoDTO(
        @NotBlank(message = "O nome do produto é obrigatório")
        @Size(max = 100, message = "O nome do produto deve ter no máximo 100 caracteres")
        String nome,

        String descricao,

        @NotNull(message = "O preço do produto é obrigatório")
        @PositiveOrZero(message = "O preço não pode ser negativo")
        @Digits(
                integer = 10,
                fraction = 2,
                message = "O preço deve ter no máximo 10 dígitos inteiros e 2 casas decimais")
        BigDecimal preco,

        @NotNull(message = "A quantidade em estoque é obrigatória")
        @PositiveOrZero(message = "A quantidade em estoque não pode ser negativa")
        Integer quantidadeEstoque,

        @NotNull(message = "A quantidade no estoque mínimo é obrigatória")
        @PositiveOrZero(message = "A quantidade no estoque mínimo não pode ser negativa")
        Integer estoqueMinimo,

        @NotNull(message = "A categoria do produto é obrigatória")
        Long categoriaId) {}
