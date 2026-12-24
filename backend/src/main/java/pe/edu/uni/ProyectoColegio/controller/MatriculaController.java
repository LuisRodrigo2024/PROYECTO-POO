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
import pe.edu.uni.ProyectoColegio.dto.MatriculaDto;
import pe.edu.uni.ProyectoColegio.security.UserPrincipal;
import pe.edu.uni.ProyectoColegio.service.ConsultasService;
import pe.edu.uni.ProyectoColegio.service.MatriculaService;

@RestController
@RequestMapping("/api/colegio")
@RequiredArgsConstructor
@Tag(name = "Matrícula", description = "Registro de matrículas y búsqueda de secciones académicas")
public class MatriculaController {

    private final MatriculaService matriculaService;
    private final ConsultasService consultasService;

    @PostMapping("/matricula")
    @Operation(summary = "Registrar matrícula", description = "Matricula a un alumno, actualiza vacantes y genera su cronograma de pagos.")
    public ResponseEntity<MatriculaDto> matricula(
            @Valid @RequestBody MatriculaDto bean,
            @AuthenticationPrincipal UserPrincipal principal) {
        if (bean.getEmp_id() <= 0 && principal != null) {
            bean.setEmp_id(principal.getCodigo());
        }
        MatriculaDto result = matriculaService.proc_Matricula(bean);
        return ResponseEntity.status(HttpStatus.CREATED).body(result);
    }

    @GetMapping("/seccion")
    @Operation(summary = "Buscar sección", description = "Obtiene el ID de sección para un nombre, grado y fecha (dd/MM/yyyy).")
    public ResponseEntity<List<Map<String, Object>>> getSecciones(
            @RequestParam String nombre,
            @RequestParam int grado,
            @RequestParam String fecha) {
        return ResponseEntity.ok(consultasService.idSecAnio(nombre, grado, fecha));
    }
}
