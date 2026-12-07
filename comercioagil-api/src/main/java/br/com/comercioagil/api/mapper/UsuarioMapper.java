package br.com.comercioagil.api.mapper;

import br.com.comercioagil.api.dto.usuario.request.CreateUsuarioDTO;
import br.com.comercioagil.api.dto.usuario.request.UpdateUsuarioDTO;
import br.com.comercioagil.api.dto.usuario.response.UsuarioResponseDTO;
import br.com.comercioagil.api.model.entity.Usuario;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface UsuarioMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "senha", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "dataCriacao", ignore = true)
    @Mapping(target = "authorities", ignore = true)
    Usuario toEntity(CreateUsuarioDTO createUsuarioDTO);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "senha", ignore = true)
    @Mapping(target = "dataCriacao", ignore = true)
    @Mapping(target = "authorities", ignore = true)
    void updateEntity(UpdateUsuarioDTO updateUsuarioDTO, @MappingTarget Usuario usuario);

    UsuarioResponseDTO toResponseDTO(Usuario usuario);
}
