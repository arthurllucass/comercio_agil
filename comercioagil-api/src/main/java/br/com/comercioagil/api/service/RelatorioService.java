package br.com.comercioagil.api.service;

import br.com.comercioagil.api.datastructure.ArvoreAvlCurvaAbc;
import br.com.comercioagil.api.dto.venda.filter.CurvaAbcFilterDTO;
import br.com.comercioagil.api.dto.venda.filter.RelatorioPeriodoFilterDTO;
import br.com.comercioagil.api.dto.venda.response.CurvaAbcResponseDTO;
import br.com.comercioagil.api.dto.venda.response.FaturamentoDiarioResponseDTO;
import br.com.comercioagil.api.dto.venda.response.FaturamentoResponseDTO;
import br.com.comercioagil.api.dto.venda.response.ItemCurvaAbcResponseDTO;
import br.com.comercioagil.api.dto.venda.response.ProdutoMaisVendidoResponseDTO;
import br.com.comercioagil.api.dto.venda.response.ProdutosMaisVendidosResponseDTO;
import br.com.comercioagil.api.exceptions.BusinessException;
import br.com.comercioagil.api.model.enums.SaleStatus;
import br.com.comercioagil.api.model.record.FaturamentoDiario;
import br.com.comercioagil.api.model.record.ProdutoVendido;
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
    private static final String MENSAGEM_SEM_VENDAS = "Nenhuma venda concluída no período informado";

    private final VendaRepository vendaRepository;

    public RelatorioService(VendaRepository vendaRepository) {
        this.vendaRepository = vendaRepository;
    }

    @Transactional(readOnly = true)
    public FaturamentoResponseDTO faturamento(RelatorioPeriodoFilterDTO filtro) {
        LocalDate dataFim = filtro.dataFim() != null ? filtro.dataFim() : LocalDate.now();
        LocalDate dataInicio = filtro.dataInicio() != null ? filtro.dataInicio() : dataFim.withDayOfMonth(1);
        validarPeriodo(dataInicio, dataFim);

        List<FaturamentoDiario> dias = vendaRepository.buscarFaturamentoDiario(dataInicio, dataFim);

        long quantidadeVendas =
                dias.stream().mapToLong(FaturamentoDiario::quantidadeVendas).sum();
        BigDecimal valorFaturado =
                dias.stream().map(FaturamentoDiario::valorFaturado).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal ticketMedio = quantidadeVendas == 0
                ? BigDecimal.ZERO
                : valorFaturado.divide(BigDecimal.valueOf(quantidadeVendas), ESCALA_PERCENTUAL, RoundingMode.HALF_UP);

        List<FaturamentoDiarioResponseDTO> diasResponse = dias.stream()
                .map(dia -> new FaturamentoDiarioResponseDTO(
                        dia.data(), dia.quantidadeVendas(), dia.valorFaturado(), dia.ticketMedio()))
                .toList();

        return new FaturamentoResponseDTO(
                dataInicio,
                dataFim,
                quantidadeVendas,
                valorFaturado.setScale(ESCALA_PERCENTUAL, RoundingMode.HALF_UP),
                ticketMedio.setScale(ESCALA_PERCENTUAL, RoundingMode.HALF_UP),
                dias.isEmpty() ? MENSAGEM_SEM_VENDAS : null,
                diasResponse);
    }

    @Transactional(readOnly = true)
    public ProdutosMaisVendidosResponseDTO produtosMaisVendidos(RelatorioPeriodoFilterDTO filtro) {
        LocalDate dataFim = filtro.dataFim() != null ? filtro.dataFim() : LocalDate.now();
        LocalDate dataInicio = filtro.dataInicio() != null ? filtro.dataInicio() : dataFim.withDayOfMonth(1);
        validarPeriodo(dataInicio, dataFim);

        List<ProdutoVendido> vendidos = vendaRepository.buscarProdutosVendidos(dataInicio, dataFim);

        List<ProdutoMaisVendidoResponseDTO> produtos = new ArrayList<>();
        for (ProdutoVendido vendido : vendidos) {
            produtos.add(new ProdutoMaisVendidoResponseDTO(
                    produtos.size() + 1,
                    vendido.produtoId(),
                    vendido.nome(),
                    vendido.quantidadeVendida(),
                    vendido.valorVendido(),
                    vendido.numeroVendas()));
        }

        long quantidadeTotal =
                vendidos.stream().mapToLong(ProdutoVendido::quantidadeVendida).sum();
        BigDecimal valorTotal =
                vendidos.stream().map(ProdutoVendido::valorVendido).reduce(BigDecimal.ZERO, BigDecimal::add);

        return new ProdutosMaisVendidosResponseDTO(
                dataInicio,
                dataFim,
                produtos.size(),
                quantidadeTotal,
                valorTotal.setScale(ESCALA_PERCENTUAL, RoundingMode.HALF_UP),
                produtos.isEmpty() ? MENSAGEM_SEM_VENDAS : null,
                produtos);
    }

    @Transactional(readOnly = true)
    public CurvaAbcResponseDTO curvaAbc(CurvaAbcFilterDTO filtro) {
        LocalDate dataFim = filtro.dataFim() != null ? filtro.dataFim() : LocalDate.now();
        LocalDate dataInicio = filtro.dataInicio() != null
                ? filtro.dataInicio()
                : dataFim.minusMonths(MESES_PERIODO_PADRAO).plusDays(1);

        validarPeriodo(dataInicio, dataFim);

        List<ValorVendidoProduto> valores = vendaRepository.somarValorVendidoPorProduto(
                SaleStatus.CONCLUIDA,
                dataInicio.atStartOfDay(),
                dataFim.plusDays(1).atStartOfDay());

        ArvoreAvlCurvaAbc arvore = new ArvoreAvlCurvaAbc();
        valores.forEach(arvore::inserir);

        BigDecimal valorTotal = arvore.total();
        List<ItemCurvaAbcResponseDTO> produtos = new ArrayList<>();

        for (ValorVendidoProduto valor : arvore.emOrdem()) {
            BigDecimal valorAcumuladoAnterior = arvore.valorAcumuladoAntes(valor);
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
        }

        return new CurvaAbcResponseDTO(
                dataInicio,
                dataFim,
                valorTotal.setScale(ESCALA_PERCENTUAL, RoundingMode.HALF_UP),
                produtos.size(),
                REGRA_CURVA_ABC,
                produtos);
    }

    private void validarPeriodo(LocalDate dataInicio, LocalDate dataFim) {
        if (dataInicio.isAfter(dataFim)) {
            throw new BusinessException("A data inicial não pode ser posterior à data final");
        }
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
