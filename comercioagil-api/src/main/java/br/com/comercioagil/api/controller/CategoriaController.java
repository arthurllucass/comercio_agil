
package br.com.comercioagil.api.controller;

import br.com.comercioagil.api.dto.categoria.request.CreateCategoriaDTO;
import br.com.comercioagil.api.dto.categoria.response.CategoriaResponseDTO;
import br.com.comercioagil.api.service.CategoriaService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import br.com.comercioagil.api.dto.categoria.filter.CategoriaFilterDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.ModelAttribute;
import br.com.comercioagil.api.dto.categoria.request.UpdateCategoriaDTO;
import org.springframework.web.bind.annotation.PutMapping;

@RestController
@RequestMapping("/api/categorias")
public class CategoriaController {

    private final CategoriaService categoriaService;

    public CategoriaController(CategoriaService categoriaService) {
        this.categoriaService = categoriaService;
    }

    @PostMapping
    public ResponseEntity<CategoriaResponseDTO> cadastrar(
            @Valid @RequestBody CreateCategoriaDTO dto) {

        CategoriaResponseDTO categoria = categoriaService.cadastrar(dto);

        return ResponseEntity.status(HttpStatus.CREATED).body(categoria);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CategoriaResponseDTO> buscarPorId(
            @PathVariable Long id) {

        CategoriaResponseDTO categoria = categoriaService.buscarPorId(id);

        return ResponseEntity.ok(categoria);
    }

    @GetMapping
    public ResponseEntity<Page<CategoriaResponseDTO>> listar(
            @ModelAttribute CategoriaFilterDTO filtro,
            @PageableDefault(size = 10) Pageable pageable) {

        Page<CategoriaResponseDTO> categorias = categoriaService.listar(filtro, pageable);

        return ResponseEntity.ok(categorias);
    }

    @PutMapping("/{id}")
    public ResponseEntity<CategoriaResponseDTO> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody UpdateCategoriaDTO dto) {

        CategoriaResponseDTO categoria = categoriaService.atualizar(id, dto);

        return ResponseEntity.ok(categoria);
    }
}
