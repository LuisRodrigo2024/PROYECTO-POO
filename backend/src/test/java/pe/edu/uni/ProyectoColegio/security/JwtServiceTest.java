package pe.edu.uni.ProyectoColegio.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import io.jsonwebtoken.JwtException;
import pe.edu.uni.ProyectoColegio.config.JwtProperties;
import pe.edu.uni.ProyectoColegio.exception.UnauthorizedException;
import pe.edu.uni.ProyectoColegio.security.JwtService.PasswordResetClaims;

class JwtServiceTest {

    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        JwtProperties props = new JwtProperties();
        props.setSecret("test-secret-key-with-at-least-32-characters-2026");
        props.setExpirationMs(3_600_000L);
        jwtService = new JwtService(props);
    }

    @Test
    void generateAndParseToken_preservesClaims() {
        UserPrincipal principal = new UserPrincipal(1, "cgomez", "CARLOS", "GOMEZ", 1, "EMPLEADO");

        String token = jwtService.generateToken(principal);
        UserPrincipal parsed = jwtService.parseToken(token);

        assertThat(parsed.getCodigo()).isEqualTo(1);
        assertThat(parsed.getUsuario()).isEqualTo("cgomez");
        assertThat(parsed.getNombre()).isEqualTo("CARLOS");
        assertThat(parsed.getApellido()).isEqualTo("GOMEZ");
        assertThat(parsed.getPosicion()).isEqualTo(1);
        assertThat(parsed.getRol()).isEqualTo("EMPLEADO");
    }

    @Test
    void passwordResetToken_roundTripsAndRejectsAuthToken() {
        String resetToken = jwtService.generatePasswordResetToken("92837465", "carlos@gcolegio.com");
        PasswordResetClaims claims = jwtService.parsePasswordResetToken(resetToken);

        assertThat(claims.dni()).isEqualTo("92837465");
        assertThat(claims.email()).isEqualTo("carlos@gcolegio.com");

        assertThatThrownBy(() -> jwtService.parseToken(resetToken))
                .isInstanceOf(JwtException.class);

        String authToken = jwtService.generateToken(
                new UserPrincipal(1, "cgomez", "CARLOS", "GOMEZ", 1, "EMPLEADO"));
        assertThatThrownBy(() -> jwtService.parsePasswordResetToken(authToken))
                .isInstanceOf(UnauthorizedException.class);
    }
}
