package br.com.comercioagil.api.mapper;

import br.com.comercioagil.api.dto.servico.request.CreateServicoDTO;
import br.com.comercioagil.api.dto.servico.request.UpdateServicoDTO;
import br.com.comercioagil.api.dto.servico.response.ServicoResponseDTO;
import br.com.comercioagil.api.model.entity.Servico;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface ServicoMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "categoria", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "dataCriacao", ignore = true)
    Servico toEntity(CreateServicoDTO dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "categoria", ignore = true)
    @Mapping(target = "dataCriacao", ignore = true)
    void updateEntity(UpdateServicoDTO dto, @MappingTarget Servico servico);

    @Mapping(target = "categoriaId", source = "categoria.id")
    @Mapping(target = "categoriaNome", source = "categoria.nome")
    ServicoResponseDTO toResponseDTO(Servico servico);
}
