package br.com.comercioagil.api.dto.painelgerencial.response;

public record ProdutoEstoqueBaixoDTO(Long id, String nome, Integer quantidadeEstoque, Integer estoqueMinimo) {}
