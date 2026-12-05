package br.com.comercioagil.api.dto.produto.response;

import br.com.comercioagil.api.model.enums.Status;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record ProdutoResponseDTO(
        Long id,
        UUID uuid,
        String nome,
        String descricao,
        BigDecimal preco,
        Integer quantidadeEstoque,
        Integer estoqueMinimo,
        Long categoriaId,
        Status status,
        LocalDateTime dataCriacao) {}
