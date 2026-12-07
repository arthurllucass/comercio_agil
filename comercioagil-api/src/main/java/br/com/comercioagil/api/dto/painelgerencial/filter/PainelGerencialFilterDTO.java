package br.com.comercioagil.api.dto.painelgerencial.filter;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;

public record PainelGerencialFilterDTO(
        @NotNull(message = "A data inicial é obrigatória") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate dataInicio,

        @NotNull(message = "A data final é obrigatória") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate dataFim) {}
