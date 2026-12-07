package br.com.comercioagil.api.dto.venda.response;

import java.math.BigDecimal;
import java.time.LocalDate;

public record FaturamentoDiarioResponseDTO(
        LocalDate data, Long quantidadeVendas, BigDecimal valorFaturado, BigDecimal ticketMedio) {}
