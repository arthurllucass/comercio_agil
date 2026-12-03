package br.com.comercioagil.api.mapper;

import br.com.comercioagil.api.dto.fornecedor.request.CreateFornecedorDTO;
import br.com.comercioagil.api.dto.fornecedor.request.UpdateFornecedorDTO;
import br.com.comercioagil.api.dto.fornecedor.response.FornecedorResponseDTO;
import br.com.comercioagil.api.model.entity.Fornecedor;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface FornecedorMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "dataCriacao", ignore = true)
    Fornecedor toEntity(CreateFornecedorDTO dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "dataCriacao", ignore = true)
    void updateEntity(UpdateFornecedorDTO dto, @MappingTarget Fornecedor fornecedor);

    FornecedorResponseDTO toResponseDTO(Fornecedor fornecedor);
}
