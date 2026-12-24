package pe.edu.uni.ProyectoColegio.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CambiarContrasenaRequest {

    @NotBlank(message = "El token de recuperación es obligatorio.")
    private String resetToken;

    @NotBlank(message = "La nueva contraseña es obligatoria.")
    @Size(min = 6, max = 64, message = "La contraseña debe tener entre 6 y 64 caracteres.")
    private String nuevaContrasena;
}
