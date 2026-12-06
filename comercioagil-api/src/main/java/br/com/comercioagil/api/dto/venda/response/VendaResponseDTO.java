package br.com.comercioagil.api.dto.venda.response;

import br.com.comercioagil.api.model.enums.PaymentStatus;
import br.com.comercioagil.api.model.enums.SaleStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record VendaResponseDTO(
        Long id,
        Long clienteId,
        String clienteNome,
        Long usuarioId,
        String usuarioNome,
        LocalDateTime dataVenda,
        BigDecimal valorTotal,
        SaleStatus status,
        PaymentStatus statusPagamento,
        List<ItemVendaResponseDTO> itens) {}
