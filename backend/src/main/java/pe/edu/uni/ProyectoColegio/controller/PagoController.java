package pe.edu.uni.ProyectoColegio.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import pe.edu.uni.ProyectoColegio.dto.FechapagoDto;
import pe.edu.uni.ProyectoColegio.dto.PagoDto;
import pe.edu.uni.ProyectoColegio.security.UserPrincipal;
import pe.edu.uni.ProyectoColegio.service.ConsultasService;
import pe.edu.uni.ProyectoColegio.service.PagoService;

@RestController
@RequestMapping("/api/colegio")
@RequiredArgsConstructor
@Tag(name = "Pagos", description = "Registro de cuotas, cálculo de moras y consulta de cronograma")
public class PagoController {

    private final PagoService pagoService;
    private final ConsultasService consultasService;

    @PostMapping("/pago")
    @Operation(summary = "Registrar pago", description = "Registra el abono de matrícula o pensión validando orden de cuotas y mora diaria.")
    public ResponseEntity<PagoDto> realizarPago(
            @Valid @RequestBody PagoDto dto,
            @AuthenticationPrincipal UserPrincipal principal) {
        if (dto.getEmp_id() <= 0 && principal != null) {
            dto.setEmp_id(principal.getCodigo());
        }
        PagoDto result = pagoService.pagoCuota(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(result);
    }

    @GetMapping("/pago/detallado")
    @Operation(summary = "Consultar pagos detallados", description = "Devuelve el cronograma de pagos con cálculo de mora según la fecha indicada.")
    public ResponseEntity<List<Map<String, Object>>> obtenerPagosDetallados(
            @RequestParam String fecha,
            @RequestParam("alu_id") int aluId) {
        return ResponseEntity.ok(consultasService.ConPagosDetallado(fecha, aluId));
    }

    @GetMapping("/consulta")
    @Operation(summary = "Reporte de cronograma en texto", description = "Genera un reporte formateado del cronograma de pagos del alumno.")
    public ResponseEntity<String> getCronograma(@RequestParam("alu_id") int aluId) {
        return ResponseEntity.ok(consultasService.cronogramaPago(aluId));
    }

    @GetMapping("/json")
    @Operation(summary = "Cronograma en JSON", description = "Lista las cuotas programadas del alumno en formato JSON.")
    public ResponseEntity<List<FechapagoDto>> pagosJSON(@RequestParam("alu_id") int aluId) {
        return ResponseEntity.ok(consultasService.pagoJSON(aluId));
    }
}
