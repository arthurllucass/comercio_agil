package br.com.comercioagil.api.dto.alerta.response;

import br.com.comercioagil.api.model.enums.Status;
import java.time.LocalDateTime;

public record AlertaResponseDTO(
        Long id,
        String tipo,
        String titulo,
        String descricao,
        LocalDateTime dataGeracao,
        Boolean visualizado,
        Status status,
        Long produtoId,
        String produtoNome,
        Integer produtoQuantidadeEstoque,
        Integer produtoEstoqueMinimo) {}
