
package br.com.comercioagil.api.mapper;

import br.com.comercioagil.api.dto.movimentacaoestoque.response.MovimentacaoEstoqueResponseDTO;
import br.com.comercioagil.api.model.entity.MovimentacaoEstoque;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface MovimentacaoEstoqueMapper {

    @Mapping(target = "produtoId", source = "produto.id")
    @Mapping(target = "produtoNome", source = "produto.nome")
    @Mapping(target = "fornecedorId", source = "fornecedor.id")
    @Mapping(target = "fornecedorNome", source = "fornecedor.razaoSocial")
    @Mapping(target = "usuarioId", source = "usuario.id")
    @Mapping(target = "usuarioNome", source = "usuario.nome")
    MovimentacaoEstoqueResponseDTO toResponseDTO(
            MovimentacaoEstoque movimentacao);
}
