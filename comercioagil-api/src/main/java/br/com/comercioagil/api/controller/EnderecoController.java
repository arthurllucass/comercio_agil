package br.com.comercioagil.api.controller;

import br.com.comercioagil.api.dto.endereco.response.EnderecoResponseDTO;
import br.com.comercioagil.api.service.EnderecoService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/enderecos")
public class EnderecoController {

    private final EnderecoService enderecoService;

    public EnderecoController(EnderecoService enderecoService) {
        this.enderecoService = enderecoService;
    }

    @GetMapping("/cep/{cep}")
    public ResponseEntity<EnderecoResponseDTO> findByCep(@PathVariable String cep) {

        EnderecoResponseDTO endereco = enderecoService.findByCep(cep);

        return ResponseEntity.ok(endereco);
    }
}
