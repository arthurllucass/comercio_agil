package br.com.comercioagil.api.dto.venda.response;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record ProdutosMaisVendidosResponseDTO(
        LocalDate dataInicio,
        LocalDate dataFim,
        Integer totalProdutos,
        Long quantidadeTotal,
        BigDecimal valorTotal,
        String mensagem,
        List<ProdutoMaisVendidoResponseDTO> produtos) {}
