package pe.edu.uni.ProyectoColegio.controller;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import pe.edu.uni.ProyectoColegio.dto.ApiMessageResponse;
import pe.edu.uni.ProyectoColegio.dto.CambiarContrasenaRequest;
import pe.edu.uni.ProyectoColegio.dto.LoginRequest;
import pe.edu.uni.ProyectoColegio.dto.LoginResponse;
import pe.edu.uni.ProyectoColegio.dto.ValidarDatosRequest;
import pe.edu.uni.ProyectoColegio.dto.ValidarDatosResponse;
import pe.edu.uni.ProyectoColegio.security.UserPrincipal;
import pe.edu.uni.ProyectoColegio.service.LoginService;
import pe.edu.uni.ProyectoColegio.service.RecuperarContrasenaService;

@RestController
@RequestMapping("/api/colegio")
@RequiredArgsConstructor
@Tag(name = "Autenticación", description = "Login JWT, validación de identidad y recuperación de contraseña")
public class AuthController {

    private final LoginService loginService;
    private final RecuperarContrasenaService recuperarContrasenaService;

    @PostMapping("/login")
    @Operation(summary = "Autenticar usuario", description = "Valida credenciales con BCrypt y emite un token JWT.")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(loginService.autenticar(request));
    }

    @PostMapping("/validar/datos")
    @Operation(summary = "Validar datos de recuperación", description = "Verifica DNI y correo y emite un token temporal (10 min) para cambiar la contraseña.")
    public ResponseEntity<ValidarDatosResponse> validarDatos(@Valid @RequestBody ValidarDatosRequest request) {
        String resetToken = recuperarContrasenaService.validarDatosYGenerarToken(
                request.getDni(), request.getEmail());
        return ResponseEntity.ok(new ValidarDatosResponse("Datos válidos.", resetToken));
    }

    @PostMapping("/cambiar/contrasena")
    @Operation(summary = "Cambiar contraseña", description = "Valida el token temporal de recuperación y actualiza la contraseña cifrada con BCrypt.")
    public ResponseEntity<ApiMessageResponse> cambiarContrasena(@Valid @RequestBody CambiarContrasenaRequest request) {
        recuperarContrasenaService.cambiarContrasenaConToken(
                request.getResetToken(), request.getNuevaContrasena());
        return ResponseEntity.ok(new ApiMessageResponse("Contraseña cambiada con éxito."));
    }

    @GetMapping("/auth/me")
    @Operation(summary = "Perfil autenticado", description = "Devuelve los datos del usuario extraídos del JWT actual.")
    public ResponseEntity<Map<String, Object>> currentUser(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(Map.of(
                "codigo", principal.getCodigo(),
                "usuario", principal.getUsuario(),
                "nombre", principal.getNombre(),
                "apellido", principal.getApellido(),
                "posicion", principal.getPosicion(),
                "rol", principal.getRol()));
    }
}
