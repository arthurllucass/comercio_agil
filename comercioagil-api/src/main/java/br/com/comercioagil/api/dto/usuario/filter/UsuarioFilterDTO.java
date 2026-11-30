package br.com.comercioagil.api.dto.usuario.filter;

import br.com.comercioagil.api.model.enums.Status;
import br.com.comercioagil.api.model.enums.UserRole;

public record UsuarioFilterDTO(String busca, UserRole role, Status status) {}
