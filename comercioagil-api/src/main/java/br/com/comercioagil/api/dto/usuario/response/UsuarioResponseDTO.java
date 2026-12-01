package br.com.comercioagil.api.dto.usuario.response;

import br.com.comercioagil.api.model.enums.Status;
import br.com.comercioagil.api.model.enums.UserRole;
import java.time.LocalDateTime;

public record UsuarioResponseDTO(
        Long id, String nome, String cpf, String email, UserRole role, Status status, LocalDateTime dataCriacao) {}
