package br.com.comercioagil.api.dto.fornecedor.filter;

import br.com.comercioagil.api.model.enums.Status;

public record FornecedorFilterDTO(String busca, String uf, Status status) {}
