package pe.edu.uni.ProyectoColegio.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class MatriculaDto {
    private int mat_id;

    @Positive(message = "El código de alumno debe ser mayor a cero.")
    private int alu_id;

    @Positive(message = "El código de sección debe ser mayor a cero.")
    private int sec_id;

    private int emp_id;

    @NotBlank(message = "El tipo de matrícula es obligatorio.")
    private String mat_tipo;

    @NotBlank(message = "La fecha de matrícula es obligatoria.")
    private String mat_fecha;

    private String mat_estado;
}