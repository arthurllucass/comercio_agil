package br.com.comercioagil.api.dto.auth.request;

import jakarta.validation.constraints.NotBlank;

public record RefreshTokenRequestDTO(
        @NotBlank(message = "O refresh token é obrigatório") String refreshToken) {}
