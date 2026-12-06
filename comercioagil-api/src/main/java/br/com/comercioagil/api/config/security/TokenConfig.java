package br.com.comercioagil.api.config.security;

import br.com.comercioagil.api.model.entity.Usuario;
import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class TokenConfig {

    @Value("${api.security.token.secret}")
    private String secret;

    @Value("${api.security.token.access-expiration}")
    private Duration accessExpiration;

    public String generateToken(Usuario usuario) {
        Instant agora = Instant.now();

        return JWT.create()
                .withClaim("userId", usuario.getId())
                .withClaim("nome", usuario.getNome())
                .withClaim("role", usuario.getRole().name())
                .withSubject(usuario.getEmail())
                .withIssuedAt(agora)
                .withExpiresAt(agora.plus(accessExpiration))
                .sign(Algorithm.HMAC256(secret));
    }

    public Optional<JWTUserData> validateToken(String token) {
        try {
            DecodedJWT decodedJWT =
                    JWT.require(Algorithm.HMAC256(secret)).build().verify(token);

            Long userId = decodedJWT.getClaim("userId").asLong();
            String role = decodedJWT.getClaim("role").asString();
            String email = decodedJWT.getSubject();

            return Optional.of(new JWTUserData(userId, role, email));
        } catch (JWTVerificationException erro) {
            return Optional.empty();
        }
    }
}
