package pe.edu.uni.ProyectoColegio.controller;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/colegio")
@Tag(name = "Sistema", description = "Estado del servicio")
public class HealthController {

    @GetMapping("/health")
    @Operation(summary = "Healthcheck", description = "Verifica que la API esté operativa.")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of(
                "status", "UP",
                "service", "ProyectoColegio",
                "version", "2.0.0"));
    }
}
