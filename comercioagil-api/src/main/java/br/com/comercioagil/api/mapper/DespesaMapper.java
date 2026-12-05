package br.com.comercioagil.api.mapper;

import br.com.comercioagil.api.dto.despesa.request.CreateDespesaDTO;
import br.com.comercioagil.api.dto.despesa.request.UpdateDespesaDTO;
import br.com.comercioagil.api.dto.despesa.response.DespesaResponseDTO;
import br.com.comercioagil.api.model.entity.Despesa;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface DespesaMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "categoria", ignore = true)
    @Mapping(target = "usuario", ignore = true)
    @Mapping(target = "dataCriacao", ignore = true)
    Despesa toEntity(CreateDespesaDTO dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "categoria", ignore = true)
    @Mapping(target = "usuario", ignore = true)
    @Mapping(target = "dataCriacao", ignore = true)
    void updateEntity(UpdateDespesaDTO dto, @MappingTarget Despesa despesa);

    @Mapping(target = "categoriaId", source = "categoria.id")
    @Mapping(target = "categoriaNome", source = "categoria.nome")
    @Mapping(target = "usuarioId", source = "usuario.id")
    @Mapping(target = "usuarioNome", source = "usuario.nome")
    DespesaResponseDTO toResponseDTO(Despesa despesa);
}
