package pe.edu.uni.ProyectoColegio.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import pe.edu.uni.ProyectoColegio.exception.ResourceNotFoundException;
import pe.edu.uni.ProyectoColegio.repository.AuthRepository;
import pe.edu.uni.ProyectoColegio.security.JwtService;
import pe.edu.uni.ProyectoColegio.security.JwtService.PasswordResetClaims;

@Service
@RequiredArgsConstructor
public class RecuperarContrasenaService {

    private final AuthRepository authRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public String validarDatosYGenerarToken(String dni, String email) {
        String dniClean = dni.trim();
        String emailClean = email.trim();
        validarDatos(dniClean, emailClean);
        return jwtService.generatePasswordResetToken(dniClean, emailClean);
    }

    public String validarDatos(String dni, String email) {
        return authRepository.findUserTypeByDniAndEmail(dni.trim(), email.trim())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Los datos proporcionados no coinciden con ningún usuario."));
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public void cambiarContrasenaConToken(String resetToken, String nuevaContrasena) {
        PasswordResetClaims claims = jwtService.parsePasswordResetToken(resetToken);
        String tipoUsuario = validarDatos(claims.dni(), claims.email());

        String encodedPassword = passwordEncoder.encode(nuevaContrasena);
        authRepository.updatePassword(tipoUsuario, claims.dni(), claims.email(), encodedPassword);
    }
}
