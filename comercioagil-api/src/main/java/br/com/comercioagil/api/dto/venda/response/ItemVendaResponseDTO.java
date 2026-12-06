package br.com.comercioagil.api.dto.venda.response;

import java.math.BigDecimal;

public record ItemVendaResponseDTO(
        Long id,
        Long produtoId,
        String produtoNome,
        Long servicoId,
        String servicoNome,
        Integer quantidade,
        BigDecimal precoUnitario,
        BigDecimal subtotal) {}
