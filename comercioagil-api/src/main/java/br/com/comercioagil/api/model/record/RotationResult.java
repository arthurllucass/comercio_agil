package br.com.comercioagil.api.model.record;

import br.com.comercioagil.api.model.entity.Usuario;

public record RotationResult(Usuario usuario, String refreshToken) {}
