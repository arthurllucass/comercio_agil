package br.com.comercioagil.api.mapper;

import br.com.comercioagil.api.dto.alerta.response.AlertaResponseDTO;
import br.com.comercioagil.api.model.entity.Alerta;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface AlertaMapper {

    @Mapping(target = "produtoId", source = "produto.id")
    @Mapping(target = "produtoNome", source = "produto.nome")
    @Mapping(target = "produtoQuantidadeEstoque", source = "produto.quantidadeEstoque")
    @Mapping(target = "produtoEstoqueMinimo", source = "produto.estoqueMinimo")
    AlertaResponseDTO toResponseDTO(Alerta alerta);
}
