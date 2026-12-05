package br.com.comercioagil.api.integration;

public record ViaCepResponse(
        String cep, String logradouro, String bairro, String localidade, String uf, Boolean erro) {}
