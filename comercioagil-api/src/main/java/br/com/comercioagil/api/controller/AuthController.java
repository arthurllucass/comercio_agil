package br.com.comercioagil.api.controller;

import br.com.comercioagil.api.dto.auth.request.AdminResetPasswordDTO;
import br.com.comercioagil.api.dto.auth.request.LoginRequestDTO;
import br.com.comercioagil.api.dto.auth.request.RefreshTokenRequestDTO;
import br.com.comercioagil.api.dto.auth.request.ResetPasswordDTO;
import br.com.comercioagil.api.dto.auth.response.LoginResponseDTO;
import br.com.comercioagil.api.dto.usuario.request.CreateUsuarioDTO;
import br.com.comercioagil.api.dto.usuario.response.UsuarioResponseDTO;
import br.com.comercioagil.api.model.entity.Usuario;
import br.com.comercioagil.api.service.AuthService;
import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> login(@Valid @RequestBody LoginRequestDTO dto) {
        return ResponseEntity.ok().body(authService.login(dto));
    }

    @PostMapping("/refresh")
    public ResponseEntity<LoginResponseDTO> refresh(@Valid @RequestBody RefreshTokenRequestDTO dto) {
        return ResponseEntity.ok().body(authService.refresh(dto));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@Valid @RequestBody RefreshTokenRequestDTO dto) {
        authService.logout(dto);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/register")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UsuarioResponseDTO> register(@Valid @RequestBody CreateUsuarioDTO dto) {
        UsuarioResponseDTO usuario = authService.register(dto);

        URI uri = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/api/usuarios/{id}")
                .buildAndExpand(usuario.id())
                .toUri();

        return ResponseEntity.created(uri).body(usuario);
    }

    @GetMapping("/me")
    public ResponseEntity<UsuarioResponseDTO> me(@AuthenticationPrincipal Usuario usuario) {
        return ResponseEntity.ok(authService.me(usuario));
    }

    @PutMapping("/reset-password")
    public ResponseEntity<Void> resetPassword(
            @AuthenticationPrincipal Usuario usuario, @Valid @RequestBody ResetPasswordDTO dto) {
        authService.resetPassword(usuario, dto);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/users/{id}/reset-password")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> resetPasswordByAdmin(
            @AuthenticationPrincipal Usuario usuario,
            @PathVariable Long id,
            @Valid @RequestBody AdminResetPasswordDTO dto) {
        authService.resetPasswordByAdmin(usuario, id, dto);
        return ResponseEntity.noContent().build();
    }
}
