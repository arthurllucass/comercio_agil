package br.com.comercioagil.api.dto.painelgerencial.response;

public record ProdutoEstoqueBaixoResponseDTO(Long id, String nome, Integer quantidadeEstoque, Integer estoqueMinimo) {}
