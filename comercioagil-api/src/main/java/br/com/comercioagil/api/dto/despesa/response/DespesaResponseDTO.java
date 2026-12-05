package br.com.comercioagil.api.dto.despesa.response;

import br.com.comercioagil.api.model.enums.PaymentStatus;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record DespesaResponseDTO(
        Long id,
        String descricao,
        BigDecimal valor,
        LocalDate dataDespesa,
        LocalDate dataPagamento,
        PaymentStatus statusPagamento,
        Long categoriaId,
        String categoriaNome,
        Long usuarioId,
        String usuarioNome,
        LocalDateTime dataCriacao) {}
