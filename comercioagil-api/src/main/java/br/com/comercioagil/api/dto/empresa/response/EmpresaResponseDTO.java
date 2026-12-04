package br.com.comercioagil.api.dto.empresa.response;

public record EmpresaResponseDTO(
        String cnpj,
        String razaoSocial,
        String email,
        String telefone,
        String cep,
        String logradouro,
        String numero,
        String complemento,
        String bairro,
        String cidade,
        String uf) {}
