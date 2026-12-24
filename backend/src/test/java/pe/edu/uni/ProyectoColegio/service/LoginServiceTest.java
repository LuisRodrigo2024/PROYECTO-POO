package pe.edu.uni.ProyectoColegio.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import pe.edu.uni.ProyectoColegio.config.JwtProperties;
import pe.edu.uni.ProyectoColegio.dto.LoginRequest;
import pe.edu.uni.ProyectoColegio.dto.LoginResponse;
import pe.edu.uni.ProyectoColegio.exception.UnauthorizedException;
import pe.edu.uni.ProyectoColegio.repository.AuthRepository;
import pe.edu.uni.ProyectoColegio.repository.AuthRepository.AccountRecord;
import pe.edu.uni.ProyectoColegio.security.JwtService;

@ExtendWith(MockitoExtension.class)
class LoginServiceTest {

    @Mock
    private AuthRepository authRepository;

    private PasswordEncoder passwordEncoder;
    private LoginService loginService;

    @BeforeEach
    void setUp() {
        passwordEncoder = new BCryptPasswordEncoder();
        JwtProperties props = new JwtProperties();
        props.setSecret("test-secret-key-with-at-least-32-characters-2026");
        props.setExpirationMs(3_600_000L);
        loginService = new LoginService(authRepository, passwordEncoder, new JwtService(props));
    }

    @Test
    void autenticar_withValidBCryptCredentials_returnsJwtResponse() {
        String hash = passwordEncoder.encode("987654");
        AccountRecord account = new AccountRecord(1, "cgomez", "GOMEZ", "CARLOS", hash, 1, "EMPLEADO");
        when(authRepository.findAccountByUsername("cgomez")).thenReturn(Optional.of(account));

        LoginResponse response = loginService.autenticar(new LoginRequest("cgomez", "987654"));

        assertThat(response.getToken()).isNotBlank();
        assertThat(response.getTokenType()).isEqualTo("Bearer");
        assertThat(response.getCodigo()).isEqualTo(1);
        assertThat(response.getRol()).isEqualTo("EMPLEADO");
    }

    @Test
    void autenticar_withInvalidPassword_throwsUnauthorized() {
        String hash = passwordEncoder.encode("987654");
        AccountRecord account = new AccountRecord(1, "cgomez", "GOMEZ", "CARLOS", hash, 1, "EMPLEADO");
        when(authRepository.findAccountByUsername("cgomez")).thenReturn(Optional.of(account));

        assertThatThrownBy(() -> loginService.autenticar(new LoginRequest("cgomez", "wrong")))
                .isInstanceOf(UnauthorizedException.class);
    }

    @Test
    void autenticar_withSeedHashFormat_matchesCleanly() {
        // Hash generated in database/02-seed.sql for cgomez ('987654')
        String seedHash = "$2a$10$eJkZFL/V56p6iaU3wADOe.evcJF6c087pUtozJvSz4lmIK5cNhx5a";
        assertThat(passwordEncoder.matches("987654", seedHash)).isTrue();
    }
}
