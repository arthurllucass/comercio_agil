package br.com.comercioagil.api.model.record;

import java.math.BigDecimal;

public record ValorVendidoProduto(Long produtoId, String nome, Long quantidadeVendida, BigDecimal valorVendido) {}
