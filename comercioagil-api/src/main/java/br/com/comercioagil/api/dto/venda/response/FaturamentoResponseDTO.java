package br.com.comercioagil.api.dto.venda.response;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record FaturamentoResponseDTO(
        LocalDate dataInicio,
        LocalDate dataFim,
        Long quantidadeVendas,
        BigDecimal valorFaturado,
        BigDecimal ticketMedio,
        String mensagem,
        List<FaturamentoDiarioResponseDTO> dias) {}
