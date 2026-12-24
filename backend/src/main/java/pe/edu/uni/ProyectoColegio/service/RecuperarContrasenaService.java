package pe.edu.uni.ProyectoColegio.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import pe.edu.uni.ProyectoColegio.exception.ResourceNotFoundException;
import pe.edu.uni.ProyectoColegio.repository.AuthRepository;

@Service
@RequiredArgsConstructor
public class RecuperarContrasenaService {

    private final AuthRepository authRepository;
    private final PasswordEncoder passwordEncoder;

    public String validarDatos(String dni, String email) {
        return authRepository.findUserTypeByDniAndEmail(dni.trim(), email.trim())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Los datos proporcionados no coinciden con ningún usuario."));
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public void cambiarContrasena(String dni, String email, String nuevaContrasena) {
        String dniClean = dni.trim();
        String emailClean = email.trim();
        String tipoUsuario = validarDatos(dniClean, emailClean);

        String encodedPassword = passwordEncoder.encode(nuevaContrasena);
        authRepository.updatePassword(tipoUsuario, dniClean, emailClean, encodedPassword);
    }
}
