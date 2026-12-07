package br.com.comercioagil.api.dto.venda.response;

import java.math.BigDecimal;

public record ProdutoMaisVendidoResponseDTO(
        Integer posicao,
        Long produtoId,
        String nome,
        Long quantidadeVendida,
        BigDecimal valorVendido,
        Long numeroVendas) {}
