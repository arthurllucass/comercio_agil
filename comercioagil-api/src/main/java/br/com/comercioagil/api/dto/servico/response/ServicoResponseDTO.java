package br.com.comercioagil.api.dto.servico.response;

import br.com.comercioagil.api.model.enums.Status;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ServicoResponseDTO(
        Long id,
        String nome,
        String descricao,
        BigDecimal preco,
        Long categoriaId,
        String categoriaNome,
        Status status,
        LocalDateTime dataCriacao) {}
