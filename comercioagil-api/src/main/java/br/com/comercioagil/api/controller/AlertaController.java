package br.com.comercioagil.api.controller;

import br.com.comercioagil.api.dto.alerta.filter.AlertaFilterDTO;
import br.com.comercioagil.api.dto.alerta.response.AlertaResponseDTO;
import br.com.comercioagil.api.service.AlertaService;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/alertas")
@PreAuthorize("hasRole('ADMIN')")
public class AlertaController {

    private final AlertaService alertaService;

    public AlertaController(AlertaService alertaService) {
        this.alertaService = alertaService;
    }

    @GetMapping
    public ResponseEntity<PagedModel<AlertaResponseDTO>> findAll(
            AlertaFilterDTO filtro,
            @PageableDefault(size = 10, sort = "dataGeracao", direction = Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(new PagedModel<>(alertaService.findAll(filtro, pageable)));
    }

    @PatchMapping("/{id}/visualizado")
    public ResponseEntity<AlertaResponseDTO> marcarComoVisualizado(@PathVariable Long id) {
        return ResponseEntity.ok(alertaService.marcarComoVisualizado(id));
    }
}
