package pe.edu.uni.ProyectoColegio.security;

import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Map;

import javax.crypto.SecretKey;

import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import pe.edu.uni.ProyectoColegio.config.JwtProperties;
import pe.edu.uni.ProyectoColegio.exception.UnauthorizedException;

@Service
public class JwtService {

    private static final String PURPOSE_AUTH = "AUTH";
    private static final String PURPOSE_PASSWORD_RESET = "PASSWORD_RESET";
    private static final long PASSWORD_RESET_TTL_MS = 10 * 60 * 1000L;

    private final JwtProperties jwtProperties;
    private final SecretKey signingKey;

    public record PasswordResetClaims(String dni, String email) {
    }

    public JwtService(JwtProperties jwtProperties) {
        this.jwtProperties = jwtProperties;
        this.signingKey = Keys.hmacShaKeyFor(jwtProperties.getSecret().getBytes(StandardCharsets.UTF_8));
    }

    public String generateToken(UserPrincipal principal) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + jwtProperties.getExpirationMs());

        return Jwts.builder()
                .subject(principal.getUsuario())
                .claims(Map.of(
                        "purpose", PURPOSE_AUTH,
                        "codigo", principal.getCodigo(),
                        "nombre", principal.getNombre(),
                        "apellido", principal.getApellido(),
                        "posicion", principal.getPosicion(),
                        "rol", principal.getRol()))
                .issuedAt(now)
                .expiration(expiry)
                .signWith(signingKey)
                .compact();
    }

    public UserPrincipal parseToken(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();

        String purpose = claims.get("purpose", String.class);
        if (purpose != null && !PURPOSE_AUTH.equals(purpose)) {
            throw new JwtException("Token inválido para autenticación.");
        }

        return new UserPrincipal(
                claims.get("codigo", Integer.class),
                claims.getSubject(),
                claims.get("nombre", String.class),
                claims.get("apellido", String.class),
                claims.get("posicion", Integer.class),
                claims.get("rol", String.class));
    }

    public String generatePasswordResetToken(String dni, String email) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + PASSWORD_RESET_TTL_MS);

        return Jwts.builder()
                .subject(dni)
                .claims(Map.of(
                        "purpose", PURPOSE_PASSWORD_RESET,
                        "dni", dni,
                        "email", email))
                .issuedAt(now)
                .expiration(expiry)
                .signWith(signingKey)
                .compact();
    }

    public PasswordResetClaims parsePasswordResetToken(String token) {
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(signingKey)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();

            if (!PURPOSE_PASSWORD_RESET.equals(claims.get("purpose", String.class))) {
                throw new UnauthorizedException("Token de recuperación inválido.");
            }
            String dni = claims.get("dni", String.class);
            String email = claims.get("email", String.class);
            if (dni == null || email == null) {
                throw new UnauthorizedException("Token de recuperación incompleto.");
            }
            return new PasswordResetClaims(dni, email);
        } catch (JwtException | IllegalArgumentException ex) {
            throw new UnauthorizedException("El token de recuperación es inválido o ha expirado.");
        }
    }

    public long getExpirationMs() {
        return jwtProperties.getExpirationMs();
    }
}
