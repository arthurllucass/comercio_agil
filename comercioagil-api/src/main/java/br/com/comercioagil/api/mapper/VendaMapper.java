package br.com.comercioagil.api.mapper;

import br.com.comercioagil.api.dto.venda.response.ItemVendaResponseDTO;
import br.com.comercioagil.api.dto.venda.response.VendaResponseDTO;
import br.com.comercioagil.api.model.entity.ItemVenda;
import br.com.comercioagil.api.model.entity.Venda;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface VendaMapper {

    @Mapping(target = "clienteId", source = "cliente.id")
    @Mapping(target = "clienteNome", source = "cliente.nome")
    @Mapping(target = "usuarioId", source = "usuario.id")
    @Mapping(target = "usuarioNome", source = "usuario.nome")
    VendaResponseDTO toResponseDTO(Venda venda);

    @Mapping(target = "produtoId", source = "produto.id")
    @Mapping(target = "produtoNome", source = "produto.nome")
    @Mapping(target = "servicoId", source = "servico.id")
    @Mapping(target = "servicoNome", source = "servico.nome")
    ItemVendaResponseDTO toItemResponseDTO(ItemVenda item);
}
