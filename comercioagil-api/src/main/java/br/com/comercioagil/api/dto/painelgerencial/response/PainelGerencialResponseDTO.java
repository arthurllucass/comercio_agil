package br.com.comercioagil.api.dto.painelgerencial.response;

import java.math.BigDecimal;
import java.util.List;

public record PainelGerencialResponseDTO(
        BigDecimal faturamentoTotal,
        BigDecimal despesasTotais,
        List<ProdutoMaisVendidoResponseDTO> produtosMaisVendidos,
        List<ProdutoEstoqueBaixoResponseDTO> produtosEstoqueBaixo) {}
