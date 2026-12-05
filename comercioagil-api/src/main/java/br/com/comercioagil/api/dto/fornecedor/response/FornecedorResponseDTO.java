package br.com.comercioagil.api.dto.fornecedor.response;

import br.com.comercioagil.api.model.enums.Status;
import java.time.LocalDateTime;

public record FornecedorResponseDTO(
        Long id,
        String razaoSocial,
        String cnpj,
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
