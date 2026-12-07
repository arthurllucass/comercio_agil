package br.com.comercioagil.api.dto.venda.response;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record CurvaAbcResponseDTO(
        LocalDate dataInicio,
        LocalDate dataFim,
        BigDecimal valorTotal,
        Integer totalProdutos,
        String regra,
        List<ItemCurvaAbcResponseDTO> produtos) {}
