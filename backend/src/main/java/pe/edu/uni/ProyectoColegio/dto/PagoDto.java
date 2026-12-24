package pe.edu.uni.ProyectoColegio.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PagoDto {

    @Positive(message = "El ID de cronograma debe ser mayor a cero.")
    private int cro_id;

    private int emp_id;

    private int pag_pension;

    @PositiveOrZero(message = "El importe de pago no puede ser negativo.")
    private double pag_importe;

    @NotBlank(message = "La fecha de pago es obligatoria.")
    private String pag_fecha;

    private String pag_fecha_prog;
}
