package br.com.comercioagil.api.mapper;

import br.com.comercioagil.api.dto.produto.request.CreateProdutoDTO;
import br.com.comercioagil.api.dto.produto.request.UpdateProdutoDTO;
import br.com.comercioagil.api.dto.produto.response.ProdutoResponseDTO;
import br.com.comercioagil.api.model.entity.Produto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface ProdutoMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "uuid", ignore = true)
    @Mapping(target = "categoria", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "dataCriacao", ignore = true)
    @Mapping(target = "quantidadeEstoque", defaultValue = "0")
    Produto toEntity(CreateProdutoDTO dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "uuid", ignore = true)
    @Mapping(target = "categoria", ignore = true)
    @Mapping(target = "dataCriacao", ignore = true)
    @Mapping(target = "quantidadeEstoque", ignore = true)
    void updateEntity(UpdateProdutoDTO dto, @MappingTarget Produto produto);

    @Mapping(target = "categoriaId", source = "categoria.id")
    ProdutoResponseDTO toResponseDTO(Produto produto);
}