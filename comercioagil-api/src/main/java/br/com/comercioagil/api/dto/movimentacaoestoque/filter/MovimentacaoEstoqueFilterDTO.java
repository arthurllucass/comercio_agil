
package br.com.comercioagil.api.dto.movimentacaoestoque.filter;

import br.com.comercioagil.api.model.enums.MovementType;
import java.time.LocalDateTime;

public record MovimentacaoEstoqueFilterDTO(
        Long produtoId,
        MovementType tipo,
        Long usuarioId,
        LocalDateTime dataInicio,
        LocalDateTime dataFim) {
}
