package br.com.comercioagil.api.controller;

import br.com.comercioagil.api.dto.empresa.response.EmpresaResponseDTO;
import br.com.comercioagil.api.service.EmpresaService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/empresas")
public class EmpresaController {

    private final EmpresaService empresaService;

    public EmpresaController(EmpresaService empresaService) {
        this.empresaService = empresaService;
    }

    @GetMapping("/cnpj/{cnpj}")
    public ResponseEntity<EmpresaResponseDTO> findByCnpj(@PathVariable String cnpj) {

        EmpresaResponseDTO empresa = empresaService.findByCnpj(cnpj);

        return ResponseEntity.ok(empresa);
    }
}
