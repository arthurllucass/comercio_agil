package br.com.comercioagil.api.mapper;
import br.com.comercioagil.api.dto.categoria.response.CategoriaResponseDTO;
import br.com.comercioagil.api.model.entity.Categoria;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface CategoriaMapper {
    CategoriaResponseDTO toResponseDTO(Categoria categoria);


}
