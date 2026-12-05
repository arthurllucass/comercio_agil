package br.com.comercioagil.api.dto.produto.filter;

import br.com.comercioagil.api.model.enums.Status;

public record ProdutoFilterDTO(String nome, Long categoriaId, Status status) {}
