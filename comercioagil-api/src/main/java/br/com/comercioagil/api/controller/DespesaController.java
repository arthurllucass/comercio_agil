package br.com.comercioagil.api.controller;

import br.com.comercioagil.api.dto.despesa.filter.DespesaFilterDTO;
import br.com.comercioagil.api.dto.despesa.request.CreateDespesaDTO;
import br.com.comercioagil.api.dto.despesa.request.UpdateDespesaDTO;
import br.com.comercioagil.api.dto.despesa.response.DespesaResponseDTO;
import br.com.comercioagil.api.model.entity.Usuario;
import br.com.comercioagil.api.service.DespesaService;
import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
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
@RequestMapping("/api/despesas")
@PreAuthorize("hasRole('ADMIN')")
public class DespesaController {

    private final DespesaService despesaService;

    public DespesaController(DespesaService despesaService) {
        this.despesaService = despesaService;
    }

    @GetMapping
    public ResponseEntity<PagedModel<DespesaResponseDTO>> findAll(
            DespesaFilterDTO filtro,
            @PageableDefault(
                            size = 10,
                            sort = {"dataDespesa", "id"},
                            direction = Sort.Direction.DESC)
                    Pageable pageable) {
        return ResponseEntity.ok(new PagedModel<>(despesaService.findAll(filtro, pageable)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<DespesaResponseDTO> findById(@PathVariable Long id) {
        return ResponseEntity.ok(despesaService.findById(id));
    }

    @PostMapping
    public ResponseEntity<DespesaResponseDTO> create(
            @AuthenticationPrincipal Usuario usuario, @Valid @RequestBody CreateDespesaDTO dto) {
        DespesaResponseDTO despesa = despesaService.create(dto, usuario);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(despesa.id())
                .toUri();

        return ResponseEntity.created(location).body(despesa);
    }

    @PutMapping("/{id}")
    public ResponseEntity<DespesaResponseDTO> update(@PathVariable Long id, @Valid @RequestBody UpdateDespesaDTO dto) {
        return ResponseEntity.ok(despesaService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        despesaService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
