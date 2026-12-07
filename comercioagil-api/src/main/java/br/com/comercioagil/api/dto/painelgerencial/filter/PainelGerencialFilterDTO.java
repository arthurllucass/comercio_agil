package br.com.comercioagil.api.dto.painelgerencial.filter;

import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;

public record PainelGerencialFilterDTO(
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInicio,
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataFim) {}
