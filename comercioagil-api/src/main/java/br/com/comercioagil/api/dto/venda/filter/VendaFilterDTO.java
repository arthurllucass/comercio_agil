package br.com.comercioagil.api.dto.venda.filter;

import br.com.comercioagil.api.model.enums.PaymentStatus;
import br.com.comercioagil.api.model.enums.SaleStatus;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;

public record VendaFilterDTO(
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInicio,
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataFim,
        Long clienteId,
        SaleStatus status,
        PaymentStatus statusPagamento,
        Long usuarioId) {}
