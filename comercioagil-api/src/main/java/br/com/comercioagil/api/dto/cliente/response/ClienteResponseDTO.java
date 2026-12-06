package br.com.comercioagil.api.dto.cliente.response;

import br.com.comercioagil.api.model.enums.ClientType;
import br.com.comercioagil.api.model.enums.Status;
import java.time.LocalDateTime;

public record ClienteResponseDTO(
        Long id,
        String nome,
        ClientType tipo,
        String documento,
        String email,
        String telefone,
        String cep,
        String logradouro,
        String numero,
        String complemento,
        String bairro,
        String cidade,
        String uf,
        Status status,
        LocalDateTime dataCriacao) {}
