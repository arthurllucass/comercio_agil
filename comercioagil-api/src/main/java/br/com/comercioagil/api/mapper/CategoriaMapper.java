package br.com.comercioagil.api.mapper;

import br.com.comercioagil.api.dto.categoria.request.CreateCategoriaDTO;
import br.com.comercioagil.api.dto.categoria.request.UpdateCategoriaDTO;
import br.com.comercioagil.api.dto.categoria.response.CategoriaResponseDTO;
import br.com.comercioagil.api.model.entity.Categoria;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface CategoriaMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", ignore = true)
    Categoria toEntity(CreateCategoriaDTO dto);

    @Mapping(target = "id", ignore = true)
    void updateEntity(UpdateCategoriaDTO dto, @MappingTarget Categoria categoria);

    CategoriaResponseDTO toResponseDTO(Categoria categoria);
}