package br.com.comercioagil.api.service;

import br.com.comercioagil.api.dto.venda.filter.CurvaAbcFilterDTO;
import br.com.comercioagil.api.dto.venda.response.CurvaAbcResponseDTO;
import br.com.comercioagil.api.dto.venda.response.ItemCurvaAbcResponseDTO;
import br.com.comercioagil.api.exceptions.BusinessException;
import br.com.comercioagil.api.model.enums.SaleStatus;
import br.com.comercioagil.api.model.record.ValorVendidoProduto;
import br.com.comercioagil.api.repository.VendaRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RelatorioService {

    private static final BigDecimal CEM = BigDecimal.valueOf(100);
    private static final BigDecimal LIMITE_CLASSE_A = BigDecimal.valueOf(80);
    private static final BigDecimal LIMITE_CLASSE_B = BigDecimal.valueOf(95);
    private static final int MESES_PERIODO_PADRAO = 12;
    private static final int ESCALA_CALCULO = 10;
    private static final int ESCALA_PERCENTUAL = 2;
    private static final Locale PT_BR = Locale.forLanguageTag("pt-BR");
    private static final String REGRA_CURVA_ABC = "Produtos ordenados pelo valor vendido (quantidade x preço unitário)"
            + " em vendas concluídas no período. A classe é definida pela participação acumulada antes do produto:"
            + " abaixo de 80% é A, abaixo de 95% é B e o restante é C.";

    private final VendaRepository vendaRepository;

    public RelatorioService(VendaRepository vendaRepository) {
        this.vendaRepository = vendaRepository;
    }

    @Transactional(readOnly = true)
    public CurvaAbcResponseDTO curvaAbc(CurvaAbcFilterDTO filtro) {
        LocalDate dataFim = filtro.dataFim() != null ? filtro.dataFim() : LocalDate.now();
        LocalDate dataInicio = filtro.dataInicio() != null
                ? filtro.dataInicio()
                : dataFim.minusMonths(MESES_PERIODO_PADRAO).plusDays(1);

        if (dataInicio.isAfter(dataFim)) {
            throw new BusinessException("A data inicial não pode ser posterior à data final");
        }

        List<ValorVendidoProduto> valores = vendaRepository.somarValorVendidoPorProduto(
                SaleStatus.CONCLUIDA,
                dataInicio.atStartOfDay(),
                dataFim.plusDays(1).atStartOfDay());

        BigDecimal valorTotal =
                valores.stream().map(ValorVendidoProduto::valorVendido).reduce(BigDecimal.ZERO, BigDecimal::add);

        List<ItemCurvaAbcResponseDTO> produtos = new ArrayList<>();
        BigDecimal valorAcumuladoAnterior = BigDecimal.ZERO;

        for (ValorVendidoProduto valor : valores) {
            BigDecimal valorAcumulado = valorAcumuladoAnterior.add(valor.valorVendido());
            BigDecimal participacao = percentualDe(valor.valorVendido(), valorTotal);
            BigDecimal acumuladaAnterior = percentualDe(valorAcumuladoAnterior, valorTotal);
            BigDecimal acumulada = percentualDe(valorAcumulado, valorTotal);
            String classe = classificar(valorAcumuladoAnterior, valorTotal);

            produtos.add(new ItemCurvaAbcResponseDTO(
                    produtos.size() + 1,
                    valor.produtoId(),
                    valor.nome(),
                    valor.quantidadeVendida(),
                    valor.valorVendido(),
                    percentual(participacao),
                    percentual(acumulada),
                    classe,
                    justificar(acumuladaAnterior, classe)));

            valorAcumuladoAnterior = valorAcumulado;
        }

        return new CurvaAbcResponseDTO(
                dataInicio,
                dataFim,
                valorTotal.setScale(ESCALA_PERCENTUAL, RoundingMode.HALF_UP),
                produtos.size(),
                REGRA_CURVA_ABC,
                produtos);
    }

    private BigDecimal percentualDe(BigDecimal valor, BigDecimal total) {
        return valor.multiply(CEM).divide(total, ESCALA_CALCULO, RoundingMode.HALF_UP);
    }

    private String classificar(BigDecimal valorAcumuladoAnterior, BigDecimal valorTotal) {
        BigDecimal acumuladoEmCem = valorAcumuladoAnterior.multiply(CEM);

        if (acumuladoEmCem.compareTo(LIMITE_CLASSE_A.multiply(valorTotal)) < 0) {
            return "A";
        }

        if (acumuladoEmCem.compareTo(LIMITE_CLASSE_B.multiply(valorTotal)) < 0) {
            return "B";
        }

        return "C";
    }

    private String justificar(BigDecimal acumuladaAnterior, String classe) {
        String anterior = String.format(PT_BR, "%.2f%%", percentual(acumuladaAnterior));
        return switch (classe) {
            case "A" -> "Participação acumulada antes do produto de " + anterior + ", abaixo de 80%: classe A";
            case "B" -> "Participação acumulada antes do produto de " + anterior + ", entre 80% e 95%: classe B";
            default -> "Participação acumulada antes do produto de " + anterior + ", a partir de 95%: classe C";
        };
    }

    private BigDecimal percentual(BigDecimal valor) {
        return valor.setScale(ESCALA_PERCENTUAL, RoundingMode.HALF_UP);
    }
}
