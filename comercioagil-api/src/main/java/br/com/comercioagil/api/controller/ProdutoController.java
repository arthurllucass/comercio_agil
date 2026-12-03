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
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/produtos")
public class ProdutoController {

    private final ProdutoService produtoService;

    public ProdutoController(ProdutoService produtoService) {
        this.produtoService = produtoService;
    }

    @PostMapping
    public ResponseEntity<ProdutoResponseDTO> criar(@RequestBody @Valid CreateProdutoDTO dto) {

        ProdutoResponseDTO produto = produtoService.criar(dto);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(produto.id())
                .toUri();

        return ResponseEntity.created(location).body(produto);
    }

    @GetMapping
    public ResponseEntity<PagedModel<ProdutoResponseDTO>> listar(
            @ModelAttribute ProdutoFilterDTO filtro, @PageableDefault(size = 10) Pageable pageable) {

        Page<ProdutoResponseDTO> produtos = produtoService.listar(filtro, pageable);

        return ResponseEntity.ok(new PagedModel<>(produtos));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProdutoResponseDTO> buscarPorId(@PathVariable Long id) {

        return ResponseEntity.ok(produtoService.buscarPorId(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProdutoResponseDTO> atualizar(
            @PathVariable Long id, @RequestBody @Valid UpdateProdutoDTO dto) {

        return ResponseEntity.ok(produtoService.atualizar(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {

        produtoService.excluir(id);

        return ResponseEntity.noContent().build();
    }
}
