package br.com.comercioagil.api.controller;

import br.com.comercioagil.api.dto.fornecedor.filter.FornecedorFilterDTO;
import br.com.comercioagil.api.dto.fornecedor.request.CreateFornecedorDTO;
import br.com.comercioagil.api.dto.fornecedor.request.UpdateFornecedorDTO;
import br.com.comercioagil.api.dto.fornecedor.response.FornecedorResponseDTO;
import br.com.comercioagil.api.service.FornecedorService;
import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/fornecedores")
public class FornecedorController {

    private final FornecedorService fornecedorService;

    public FornecedorController(FornecedorService fornecedorService) {
        this.fornecedorService = fornecedorService;
    }

    @GetMapping
    public ResponseEntity<PagedModel<FornecedorResponseDTO>> findAll(
            FornecedorFilterDTO filtro, @PageableDefault(size = 10, sort = "razaoSocial") Pageable pageable) {
        return ResponseEntity.ok(new PagedModel<>(fornecedorService.findAll(filtro, pageable)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<FornecedorResponseDTO> findById(@PathVariable Long id) {
        return ResponseEntity.ok(fornecedorService.findById(id));
    }

    @PostMapping
    public ResponseEntity<FornecedorResponseDTO> create(@Valid @RequestBody CreateFornecedorDTO dto) {
        FornecedorResponseDTO fornecedor = fornecedorService.create(dto);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(fornecedor.id())
                .toUri();

        return ResponseEntity.created(location).body(fornecedor);
    }

    @PutMapping("/{id}")
    public ResponseEntity<FornecedorResponseDTO> update(
            @PathVariable Long id, @Valid @RequestBody UpdateFornecedorDTO dto) {
        return ResponseEntity.ok(fornecedorService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        fornecedorService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
