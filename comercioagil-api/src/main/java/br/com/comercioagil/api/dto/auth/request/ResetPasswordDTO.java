package br.com.comercioagil.api.dto.auth.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record ResetPasswordDTO(
        @NotBlank(message = "A senha atual é obrigatória") String senhaAtual,

        @NotBlank(message = "A nova senha é obrigatória")
        @Pattern(
                regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^a-zA-Z0-9]).{8,72}$",
                message =
                        "A senha deve ter entre 8 e 72 caracteres, com letra maiúscula, letra minúscula, número e caractere especial")
        String novaSenha) {}
