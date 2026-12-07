package br.com.comercioagil.api.controller;

import br.com.comercioagil.api.dto.movimentacaoestoque.filter.MovimentacaoEstoqueFilterDTO;
import br.com.comercioagil.api.dto.movimentacaoestoque.request.CreateMovimentacaoEstoqueDTO;
import br.com.comercioagil.api.dto.movimentacaoestoque.response.MovimentacaoEstoqueResponseDTO;
import br.com.comercioagil.api.model.entity.Usuario;
import br.com.comercioagil.api.service.MovimentacaoEstoqueService;
import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/movimentacoes-estoque")
public class MovimentacaoEstoqueController {

    private final MovimentacaoEstoqueService movimentacaoEstoqueService;

    public MovimentacaoEstoqueController(MovimentacaoEstoqueService movimentacaoEstoqueService) {
        this.movimentacaoEstoqueService = movimentacaoEstoqueService;
    }

    @PostMapping
    public ResponseEntity<MovimentacaoEstoqueResponseDTO> create(
            @Valid @RequestBody CreateMovimentacaoEstoqueDTO dto, @AuthenticationPrincipal Usuario usuario) {

        MovimentacaoEstoqueResponseDTO movimentacao = movimentacaoEstoqueService.create(dto, usuario);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(movimentacao.id())
                .toUri();

        return ResponseEntity.created(location).body(movimentacao);
    }

    @GetMapping("/{id}")
    public ResponseEntity<MovimentacaoEstoqueResponseDTO> findById(@PathVariable Long id) {

        MovimentacaoEstoqueResponseDTO movimentacao = movimentacaoEstoqueService.findById(id);

        return ResponseEntity.ok(movimentacao);
    }

    @GetMapping
    public ResponseEntity<PagedModel<MovimentacaoEstoqueResponseDTO>> findAll(
            MovimentacaoEstoqueFilterDTO filtro,
            @PageableDefault(
                            size = 10,
                            sort = {"dataMovimentacao", "id"},
                            direction = Sort.Direction.DESC)
                    Pageable pageable) {

        Page<MovimentacaoEstoqueResponseDTO> movimentacoes = movimentacaoEstoqueService.findAll(filtro, pageable);

        return ResponseEntity.ok(new PagedModel<>(movimentacoes));
    }
}
