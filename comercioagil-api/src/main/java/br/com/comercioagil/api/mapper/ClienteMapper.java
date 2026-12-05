package br.com.comercioagil.api.mapper;

import br.com.comercioagil.api.dto.cliente.request.CreateClienteDTO;
import br.com.comercioagil.api.dto.cliente.request.UpdateClienteDTO;
import br.com.comercioagil.api.dto.cliente.response.ClienteResponseDTO;
import br.com.comercioagil.api.model.entity.Cliente;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface ClienteMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "dataCriacao", ignore = true)
    Cliente toEntity(CreateClienteDTO dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "dataCriacao", ignore = true)
    void updateEntity(UpdateClienteDTO dto, @MappingTarget Cliente cliente);

    ClienteResponseDTO toResponseDTO(Cliente cliente);
}
