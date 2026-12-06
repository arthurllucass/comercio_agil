package br.com.comercioagil.api.integration;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public record OpenCnpjResponse(
        String cnpj,
        @JsonProperty("razao_social") String razaoSocial,
        String email,
        List<OpenCnpjTelefoneResponse> telefones,
        String cep,
        @JsonProperty("tipo_logradouro") String tipoLogradouro,
        String logradouro,
        String numero,
        String complemento,
        String bairro,
        String municipio,
        String uf) {}
