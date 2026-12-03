package br.com.comercioagil.api.controller;

import br.com.comercioagil.api.dto.servico.filter.ServicoFilterDTO;
import br.com.comercioagil.api.dto.servico.request.CreateServicoDTO;
import br.com.comercioagil.api.dto.servico.request.UpdateServicoDTO;
import br.com.comercioagil.api.dto.servico.response.ServicoResponseDTO;
import br.com.comercioagil.api.service.ServicoService;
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
@RequestMapping("/api/servicos")
public class ServicoController {

    private final ServicoService servicoService;

    public ServicoController(ServicoService servicoService) {
        this.servicoService = servicoService;
    }

    @GetMapping
    public ResponseEntity<PagedModel<ServicoResponseDTO>> findAll(
            ServicoFilterDTO filtro, @PageableDefault(size = 10, sort = "nome") Pageable pageable) {
        return ResponseEntity.ok(new PagedModel<>(servicoService.findAll(filtro, pageable)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ServicoResponseDTO> findById(@PathVariable Long id) {
        return ResponseEntity.ok(servicoService.findById(id));
    }

    @PostMapping
    public ResponseEntity<ServicoResponseDTO> create(@Valid @RequestBody CreateServicoDTO dto) {
        ServicoResponseDTO servico = servicoService.create(dto);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(servico.id())
                .toUri();

        return ResponseEntity.created(location).body(servico);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ServicoResponseDTO> update(@PathVariable Long id, @Valid @RequestBody UpdateServicoDTO dto) {
        return ResponseEntity.ok(servicoService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        servicoService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
