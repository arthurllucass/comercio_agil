
package br.com.comercioagil.api.controller;

import br.com.comercioagil.api.dto.produto.filter.ProdutoFilterDTO;
import br.com.comercioagil.api.dto.produto.request.CreateProdutoDTO;
import br.com.comercioagil.api.dto.produto.request.UpdateProdutoDTO;
import br.com.comercioagil.api.dto.produto.response.ProdutoResponseDTO;
import br.com.comercioagil.api.service.ProdutoService;
import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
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
@RequestMapping("/api/produtos")
public class ProdutoController {

    private final ProdutoService produtoService;

    public ProdutoController(ProdutoService produtoService) {
        this.produtoService = produtoService;
    }

    @PostMapping
    public ResponseEntity<ProdutoResponseDTO> create(
            @RequestBody @Valid CreateProdutoDTO dto) {

        ProdutoResponseDTO produto = produtoService.create(dto);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(produto.id())
                .toUri();

        return ResponseEntity.created(location).body(produto);
    }

    @GetMapping
    public ResponseEntity<PagedModel<ProdutoResponseDTO>> findAll(
            ProdutoFilterDTO filtro,
            @PageableDefault(size = 10, sort = "nome", direction = Sort.Direction.ASC) Pageable pageable) {

        Page<ProdutoResponseDTO> produtos = produtoService.findAll(filtro, pageable);

        return ResponseEntity.ok(new PagedModel<>(produtos));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProdutoResponseDTO> findById(@PathVariable Long id) {
        return ResponseEntity.ok(produtoService.findById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProdutoResponseDTO> update(
            @PathVariable Long id,
            @RequestBody @Valid UpdateProdutoDTO dto) {

        return ResponseEntity.ok(produtoService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {

        produtoService.delete(id);

        return ResponseEntity.noContent().build();
    }
}
