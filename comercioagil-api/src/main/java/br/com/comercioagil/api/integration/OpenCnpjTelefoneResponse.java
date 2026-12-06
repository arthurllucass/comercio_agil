package br.com.comercioagil.api.integration;

import com.fasterxml.jackson.annotation.JsonProperty;

public record OpenCnpjTelefoneResponse(
        String ddd, String numero, @JsonProperty("is_fax") Boolean fax) {}
