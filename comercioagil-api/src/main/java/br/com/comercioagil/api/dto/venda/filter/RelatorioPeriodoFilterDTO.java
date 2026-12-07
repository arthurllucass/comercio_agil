package br.com.comercioagil.api.dto.venda.filter;

import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;

public record RelatorioPeriodoFilterDTO(
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInicio,
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataFim) {}
