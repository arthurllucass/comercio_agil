package br.com.comercioagil.api.config.security;

public record JWTUserData(Long id, String role, String email) {}
