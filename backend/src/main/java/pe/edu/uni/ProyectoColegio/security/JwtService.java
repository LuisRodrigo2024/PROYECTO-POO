package pe.edu.uni.ProyectoColegio.security;

import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Map;

import javax.crypto.SecretKey;

import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import pe.edu.uni.ProyectoColegio.config.JwtProperties;

@Service
public class JwtService {

    private final JwtProperties jwtProperties;
    private final SecretKey signingKey;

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

        return new UserPrincipal(
                claims.get("codigo", Integer.class),
                claims.getSubject(),
                claims.get("nombre", String.class),
                claims.get("apellido", String.class),
                claims.get("posicion", Integer.class),
                claims.get("rol", String.class));
    }

    public long getExpirationMs() {
        return jwtProperties.getExpirationMs();
    }
}
