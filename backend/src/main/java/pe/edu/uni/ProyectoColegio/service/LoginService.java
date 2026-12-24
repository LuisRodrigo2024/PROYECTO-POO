package pe.edu.uni.ProyectoColegio.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import pe.edu.uni.ProyectoColegio.dto.LoginRequest;
import pe.edu.uni.ProyectoColegio.dto.LoginResponse;
import pe.edu.uni.ProyectoColegio.exception.UnauthorizedException;
import pe.edu.uni.ProyectoColegio.repository.AuthRepository;
import pe.edu.uni.ProyectoColegio.repository.AuthRepository.AccountRecord;
import pe.edu.uni.ProyectoColegio.security.JwtService;
import pe.edu.uni.ProyectoColegio.security.UserPrincipal;

@Service
@RequiredArgsConstructor
public class LoginService {

    private final AuthRepository authRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public LoginResponse autenticar(LoginRequest request) {
        AccountRecord account = authRepository.findAccountByUsername(request.getUsuario().trim())
                .orElseThrow(() -> new UnauthorizedException("Usuario o contraseña incorrectos."));

        if (!passwordEncoder.matches(request.getClave(), account.claveHash())) {
            throw new UnauthorizedException("Usuario o contraseña incorrectos.");
        }

        UserPrincipal principal = new UserPrincipal(
                account.codigo(),
                account.usuario(),
                account.nombre(),
                account.apellido(),
                account.posicion(),
                account.rol());

        String token = jwtService.generateToken(principal);

        return LoginResponse.builder()
                .token(token)
                .tokenType("Bearer")
                .expiresInMs(jwtService.getExpirationMs())
                .codigo(account.codigo())
                .nombre(account.nombre())
                .apellido(account.apellido())
                .posicion(account.posicion())
                .rol(account.rol())
                .build();
    }
}
