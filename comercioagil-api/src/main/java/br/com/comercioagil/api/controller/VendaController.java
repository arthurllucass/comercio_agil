package br.com.comercioagil.api.controller;

import br.com.comercioagil.api.dto.venda.filter.VendaFilterDTO;
import br.com.comercioagil.api.dto.venda.request.CreateVendaDTO;
import br.com.comercioagil.api.dto.venda.request.UpdatePagamentoVendaDTO;
import br.com.comercioagil.api.dto.venda.response.VendaResponseDTO;
import br.com.comercioagil.api.model.entity.Usuario;
import br.com.comercioagil.api.service.VendaService;
import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/vendas")
public class VendaController {

    private final VendaService vendaService;

    public VendaController(VendaService vendaService) {
        this.vendaService = vendaService;
    }

    @PostMapping
    public ResponseEntity<VendaResponseDTO> create(
            @Valid @RequestBody CreateVendaDTO dto, @AuthenticationPrincipal Usuario usuario) {

        VendaResponseDTO venda = vendaService.create(dto, usuario);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(venda.id())
                .toUri();

        return ResponseEntity.created(location).body(venda);
    }

    @GetMapping("/{id}")
    public ResponseEntity<VendaResponseDTO> findById(@PathVariable Long id) {

        VendaResponseDTO venda = vendaService.findById(id);

        return ResponseEntity.ok(venda);
    }

    @GetMapping
    public ResponseEntity<PagedModel<VendaResponseDTO>> findAll(
            VendaFilterDTO filtro,
            @PageableDefault(size = 10, sort = "dataVenda", direction = Sort.Direction.DESC) Pageable pageable) {

        Page<VendaResponseDTO> vendas = vendaService.findAll(filtro, pageable);

        return ResponseEntity.ok(new PagedModel<>(vendas));
    }

    @PatchMapping("/{id}/pagamento")
    public ResponseEntity<VendaResponseDTO> updatePagamento(
            @PathVariable Long id, @Valid @RequestBody UpdatePagamentoVendaDTO dto) {

        VendaResponseDTO venda = vendaService.updatePagamento(id, dto);

        return ResponseEntity.ok(venda);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/{id}/cancelamento")
    public ResponseEntity<VendaResponseDTO> cancelar(@PathVariable Long id) {

        VendaResponseDTO venda = vendaService.cancelar(id);

        return ResponseEntity.ok(venda);
    }
}
