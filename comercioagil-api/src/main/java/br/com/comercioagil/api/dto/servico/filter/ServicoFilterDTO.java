package br.com.comercioagil.api.dto.servico.filter;

import br.com.comercioagil.api.model.enums.Status;

public record ServicoFilterDTO(String nome, Long categoriaId, Status status) {}
