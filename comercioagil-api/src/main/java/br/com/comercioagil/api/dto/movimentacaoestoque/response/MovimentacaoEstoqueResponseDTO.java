
package br.com.comercioagil.api.dto.movimentacaoestoque.response;

import br.com.comercioagil.api.model.enums.MovementType;
import java.time.LocalDateTime;

public record MovimentacaoEstoqueResponseDTO(
        Long id,
        Long produtoId,
        String produtoNome,
        Long fornecedorId,
        String fornecedorNome,
        Long usuarioId,
        String usuarioNome,
        MovementType tipo,
        Integer quantidade,
        LocalDateTime dataMovimentacao) {
}
