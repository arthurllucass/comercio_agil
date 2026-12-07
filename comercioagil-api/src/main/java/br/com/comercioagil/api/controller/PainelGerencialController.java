package br.com.comercioagil.api.controller;

import br.com.comercioagil.api.dto.painelgerencial.filter.PainelGerencialFilterDTO;
import br.com.comercioagil.api.dto.painelgerencial.response.PainelGerencialResponseDTO;
import br.com.comercioagil.api.service.PainelGerencialService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/painel-gerencial")
@PreAuthorize("hasRole('ADMIN')")
public class PainelGerencialController {

    private final PainelGerencialService painelGerencialService;

    public PainelGerencialController(PainelGerencialService painelGerencialService) {
        this.painelGerencialService = painelGerencialService;
    }

    @GetMapping
    public ResponseEntity<PainelGerencialResponseDTO> consultar(@Valid PainelGerencialFilterDTO filtro) {
        return ResponseEntity.ok(painelGerencialService.consultar(filtro));
    }
}
