package br.com.comercioagil.api.dto.venda.response;

import java.math.BigDecimal;

public record ItemCurvaAbcResponseDTO(
        Integer posicao,
        Long produtoId,
        String nome,
        Long quantidadeVendida,
        BigDecimal valorVendido,
        BigDecimal participacao,
        BigDecimal participacaoAcumulada,
        String classe,
        String justificativa) {}
