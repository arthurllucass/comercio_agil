package br.com.comercioagil.api.dto.alerta.filter;

import br.com.comercioagil.api.model.enums.Status;

public record AlertaFilterDTO(Status status, Boolean visualizado) {}
