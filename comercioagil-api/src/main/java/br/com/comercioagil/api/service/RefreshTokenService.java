package br.com.comercioagil.api.service;

import br.com.comercioagil.api.exceptions.InvalidTokenException;
import br.com.comercioagil.api.model.entity.RefreshToken;
import br.com.comercioagil.api.model.entity.Usuario;
import br.com.comercioagil.api.model.record.RotationResult;
import br.com.comercioagil.api.repository.RefreshTokenRepository;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RefreshTokenService {

    @Value("${api.security.token.refresh-expiration}")
    private Duration refreshExpiration;

    private final RefreshTokenRepository refreshTokenRepository;

    public RefreshTokenService(RefreshTokenRepository refreshTokenRepository) {
        this.refreshTokenRepository = refreshTokenRepository;
    }

    @Transactional
    public String generateRefreshToken(Usuario usuario) {
        String token = UUID.randomUUID().toString();
        Instant dataExpiracao = Instant.now().plus(refreshExpiration);

        refreshTokenRepository.save(new RefreshToken(hashToken(token), dataExpiracao, usuario));

        return token;
    }

    @Transactional
    public RotationResult rotateRefreshToken(String token) {
        RefreshToken refreshToken = validateRefreshToken(token);
        Usuario usuario = refreshToken.getUsuario();

        refreshTokenRepository.delete(refreshToken);

        return new RotationResult(usuario, generateRefreshToken(usuario));
    }

    @Transactional
    public void deleteRefreshToken(String token) {
        refreshTokenRepository.delete(findByToken(token));
    }

    @Transactional
    public void deleteAllByUsuario(Usuario usuario) {
        refreshTokenRepository.deleteByUsuario(usuario);
    }

    private RefreshToken validateRefreshToken(String token) {
        RefreshToken refreshToken = findByToken(token);

        if (refreshToken.getDataExpiracao().isBefore(Instant.now())) {
            refreshTokenRepository.delete(refreshToken);
            throw new InvalidTokenException("Sessão expirada");
        }

        return refreshToken;
    }

    private RefreshToken findByToken(String token) {
        return refreshTokenRepository
                .findByToken(hashToken(token))
                .orElseThrow(() -> new InvalidTokenException("Sessão inválida"));
    }

    private String hashToken(String token) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(token.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hashBytes);
        } catch (NoSuchAlgorithmException erro) {
            throw new IllegalStateException("Algoritmo SHA-256 indisponível", erro);
        }
    }
}
