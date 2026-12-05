package br.com.comercioagil.api.dto.cliente.filter;

import br.com.comercioagil.api.model.enums.ClientType;
import br.com.comercioagil.api.model.enums.Status;

public record ClienteFilterDTO(String busca, ClientType tipo, Status status) {}
