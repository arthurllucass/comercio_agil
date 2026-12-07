package br.com.comercioagil.api.service;

import br.com.comercioagil.api.config.security.TokenConfig;
import br.com.comercioagil.api.dto.auth.request.AdminResetPasswordDTO;
import br.com.comercioagil.api.dto.auth.request.LoginRequestDTO;
import br.com.comercioagil.api.dto.auth.request.RefreshTokenRequestDTO;
import br.com.comercioagil.api.dto.auth.request.ResetPasswordDTO;
import br.com.comercioagil.api.dto.auth.response.LoginResponseDTO;
import br.com.comercioagil.api.dto.usuario.request.CreateUsuarioDTO;
import br.com.comercioagil.api.dto.usuario.response.UsuarioResponseDTO;
import br.com.comercioagil.api.exceptions.BusinessException;
import br.com.comercioagil.api.exceptions.InactiveUserException;
import br.com.comercioagil.api.exceptions.InvalidCredentialsException;
import br.com.comercioagil.api.model.entity.Usuario;
import br.com.comercioagil.api.model.record.RotationResult;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final TokenConfig tokenConfig;
    private final RefreshTokenService refreshTokenService;
    private final UsuarioService usuarioService;

    public AuthService(
            AuthenticationManager authenticationManager,
            TokenConfig tokenConfig,
            RefreshTokenService refreshTokenService,
            UsuarioService usuarioService) {
        this.authenticationManager = authenticationManager;
        this.tokenConfig = tokenConfig;
        this.refreshTokenService = refreshTokenService;
        this.usuarioService = usuarioService;
    }

    @Transactional
    public LoginResponseDTO login(LoginRequestDTO dto) {
        Authentication authentication;

        try {
            authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(dto.email(), dto.senha()));
        } catch (BadCredentialsException erro) {
            throw new InvalidCredentialsException("E-mail ou senha inválidos");
        } catch (DisabledException erro) {
            throw new InactiveUserException("Usuário inativo");
        }

        Usuario usuario = (Usuario) authentication.getPrincipal();

        return new LoginResponseDTO(
                tokenConfig.generateToken(usuario), refreshTokenService.generateRefreshToken(usuario));
    }

    @Transactional
    public LoginResponseDTO refresh(RefreshTokenRequestDTO dto) {
        RotationResult resultado = refreshTokenService.rotateRefreshToken(dto.refreshToken());
        Usuario usuario = resultado.usuario();

        if (!usuario.isEnabled()) {
            throw new InactiveUserException("Usuário inativo");
        }

        return new LoginResponseDTO(tokenConfig.generateToken(usuario), resultado.refreshToken());
    }

    @Transactional
    public void logout(RefreshTokenRequestDTO dto) {
        refreshTokenService.deleteRefreshToken(dto.refreshToken());
    }

    public UsuarioResponseDTO register(CreateUsuarioDTO dto) {
        return usuarioService.create(dto);
    }

    public UsuarioResponseDTO me(Usuario usuario) {
        return usuarioService.findById(usuario.getId());
    }

    public void resetPassword(Usuario usuarioLogado, ResetPasswordDTO dto) {
        usuarioService.updatePassword(usuarioLogado.getId(), dto.senhaAtual(), dto.novaSenha());
    }

    public void resetPasswordByAdmin(Usuario usuarioLogado, Long id, AdminResetPasswordDTO dto) {
        if (usuarioLogado.getId().equals(id)) {
            throw new BusinessException(
                    "Para alterar a sua própria senha, use a troca de senha informando a senha atual");
        }

        usuarioService.resetPasswordByAdmin(id, dto.novaSenha());
    }
}
