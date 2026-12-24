package pe.edu.uni.ProyectoColegio.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import pe.edu.uni.ProyectoColegio.dto.CursosProfesorResponse;
import pe.edu.uni.ProyectoColegio.dto.HorarioJsonDto;
import pe.edu.uni.ProyectoColegio.dto.ProfesorJsonDto;
import pe.edu.uni.ProyectoColegio.service.ConsultasService;
import pe.edu.uni.ProyectoColegio.service.HorarioService;

@RestController
@RequestMapping("/api/colegio")
@RequiredArgsConstructor
@Tag(name = "Horarios y Docentes", description = "Consulta de horarios por sección o docente y cursos asignados")
public class HorarioController {

    private final HorarioService horarioService;
    private final ConsultasService consultasService;

    @GetMapping("/horario/{codigo}")
    @Operation(summary = "Horario por sección (lista)", description = "Lista los bloques horarios asignados a una sección.")
    public ResponseEntity<List<Map<String, Object>>> getHorarioSeccion(@PathVariable int codigo) {
        return ResponseEntity.ok(horarioService.horario_Seccion(codigo));
    }

    @GetMapping("/horario_profesor/{codigo1}")
    @Operation(summary = "Horario por profesor (lista)", description = "Lista los bloques horarios asignados a un docente.")
    public ResponseEntity<List<Map<String, Object>>> getHorarioProfesor(@PathVariable int codigo1) {
        return ResponseEntity.ok(horarioService.horario_Profesor(codigo1));
    }

    @GetMapping("/cursos")
    @Operation(summary = "Cursos del profesor", description = "Obtiene los datos del docente y las secciones/cursos que dicta.")
    public ResponseEntity<CursosProfesorResponse> profCursos(@RequestParam("prof_id") int profId) {
        return ResponseEntity.ok(consultasService.cursosProfesor(profId));
    }

    @GetMapping("/horario")
    @Operation(summary = "Horario de sección en texto", description = "Genera el horario semanal formateado en texto para una sección.")
    public ResponseEntity<String> getHorarios(@RequestParam("sec_id") int secId) {
        return ResponseEntity.ok(consultasService.horario(secId));
    }

    @GetMapping("/horariojson")
    @Operation(summary = "Horario semanal de sección (JSON)", description = "Devuelve la matriz semanal de horarios para una sección.")
    public ResponseEntity<List<HorarioJsonDto>> getHorariosJson(@RequestParam("sec_id") int secId) {
        return ResponseEntity.ok(consultasService.horarioJSON(secId));
    }

    @GetMapping("/horariojsonprofesor")
    @Operation(summary = "Horario semanal del profesor (JSON)", description = "Devuelve la matriz semanal de horarios para un profesor.")
    public ResponseEntity<List<HorarioJsonDto>> getHorariosJsonProfesor(@RequestParam("prof_id") int profId) {
        return ResponseEntity.ok(consultasService.horarioJsonProfesor(profId));
    }

    @GetMapping("/datosprofesor")
    @Operation(summary = "Docentes por sección", description = "Lista los cursos y profesores asignados a una sección.")
    public ResponseEntity<List<ProfesorJsonDto>> getDatosProfesor(@RequestParam("sec_id") int secId) {
        return ResponseEntity.ok(consultasService.ProfesorDatos(secId));
    }
}
