package br.com.comercioagil.api.controller;

import br.com.comercioagil.api.dto.venda.filter.CurvaAbcFilterDTO;
import br.com.comercioagil.api.dto.venda.filter.RelatorioPeriodoFilterDTO;
import br.com.comercioagil.api.dto.venda.response.CurvaAbcResponseDTO;
import br.com.comercioagil.api.dto.venda.response.FaturamentoResponseDTO;
import br.com.comercioagil.api.dto.venda.response.ProdutosMaisVendidosResponseDTO;
import br.com.comercioagil.api.service.RelatorioService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/relatorios")
@PreAuthorize("hasRole('ADMIN')")
public class RelatorioController {

    private final RelatorioService relatorioService;

    public RelatorioController(RelatorioService relatorioService) {
        this.relatorioService = relatorioService;
    }

    @GetMapping("/curva-abc")
    public ResponseEntity<CurvaAbcResponseDTO> curvaAbc(CurvaAbcFilterDTO filtro) {

        CurvaAbcResponseDTO curvaAbc = relatorioService.curvaAbc(filtro);

        return ResponseEntity.ok(curvaAbc);
    }

    @GetMapping("/faturamento")
    public ResponseEntity<FaturamentoResponseDTO> faturamento(RelatorioPeriodoFilterDTO filtro) {

        FaturamentoResponseDTO faturamento = relatorioService.faturamento(filtro);

        return ResponseEntity.ok(faturamento);
    }

    @GetMapping("/produtos-mais-vendidos")
    public ResponseEntity<ProdutosMaisVendidosResponseDTO> produtosMaisVendidos(RelatorioPeriodoFilterDTO filtro) {

        ProdutosMaisVendidosResponseDTO produtos = relatorioService.produtosMaisVendidos(filtro);

        return ResponseEntity.ok(produtos);
    }
}
