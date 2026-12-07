package br.com.comercioagil.api.model.record;

import java.math.BigDecimal;
import java.time.LocalDate;

public record FaturamentoDiario(
        LocalDate data, Long quantidadeVendas, BigDecimal valorFaturado, BigDecimal ticketMedio) {}
