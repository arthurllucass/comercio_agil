package br.com.comercioagil.api.dto.movimentacaoestoque.filter;

import br.com.comercioagil.api.model.enums.MovementType;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;

public record MovimentacaoEstoqueFilterDTO(
        Long produtoId,
        MovementType tipo,
        Long usuarioId,
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInicio,
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataFim) {}
