package br.com.comercioagil.api.dto.despesa.filter;

import br.com.comercioagil.api.model.enums.PaymentStatus;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;

public record DespesaFilterDTO(
        String descricao,
        Long categoriaId,
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInicio,
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataFim,
        PaymentStatus statusPagamento) {}
