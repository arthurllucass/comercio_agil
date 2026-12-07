package br.com.comercioagil.api.model.record;

import java.math.BigDecimal;

public record ProdutoVendido(
        Long produtoId, String nome, Long quantidadeVendida, BigDecimal valorVendido, Long numeroVendas) {}
