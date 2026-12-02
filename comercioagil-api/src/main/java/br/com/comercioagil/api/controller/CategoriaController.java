
package br.com.comercioagil.api.controller;

import java.net.URI;

import br.com.comercioagil.api.dto.categoria.request.CreateCategoriaDTO;
import br.com.comercioagil.api.dto.categoria.request.UpdateCategoriaDTO;
import br.com.comercioagil.api.dto.categoria.filter.CategoriaFilterDTO;
import br.com.comercioagil.api.dto.categoria.response.CategoriaResponseDTO;
import br.com.comercioagil.api.service.CategoriaService;

import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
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
@RequestMapping("/api/categorias")
public class CategoriaController {

    private final CategoriaService categoriaService;

    public CategoriaController(CategoriaService categoriaService) {
        this.categoriaService = categoriaService;
    }

    @PostMapping
    public ResponseEntity<CategoriaResponseDTO> create(
            @Valid @RequestBody CreateCategoriaDTO dto) {

        CategoriaResponseDTO categoria = categoriaService.create(dto);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(categoria.id())
                .toUri();

        return ResponseEntity.created(location).body(categoria);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CategoriaResponseDTO> findById(
            @PathVariable Long id) {

        CategoriaResponseDTO categoria = categoriaService.findById(id);

        return ResponseEntity.ok(categoria);
    }

    @GetMapping
    public ResponseEntity<PagedModel<CategoriaResponseDTO>> findAll(
            CategoriaFilterDTO filtro,
            @PageableDefault(size = 10, sort = "nome") Pageable pageable) {

        Page<CategoriaResponseDTO> categorias = categoriaService.findAll(filtro, pageable);

        return ResponseEntity.ok(new PagedModel<>(categorias));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CategoriaResponseDTO> update(
            @PathVariable Long id,
            @Valid @RequestBody UpdateCategoriaDTO dto) {

        CategoriaResponseDTO categoria = categoriaService.update(id, dto);

        return ResponseEntity.ok(categoria);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {

        categoriaService.delete(id);

        return ResponseEntity.noContent().build();
    }
}
