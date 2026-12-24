package pe.edu.uni.ProyectoColegio.service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import pe.edu.uni.ProyectoColegio.dto.CursosProfesorResponse;
import pe.edu.uni.ProyectoColegio.dto.FechapagoDto;
import pe.edu.uni.ProyectoColegio.dto.HoraDto;
import pe.edu.uni.ProyectoColegio.dto.HorarioDto;
import pe.edu.uni.ProyectoColegio.dto.HorarioJsonDto;
import pe.edu.uni.ProyectoColegio.dto.ProfesorJsonDto;
import pe.edu.uni.ProyectoColegio.exception.BusinessRuleException;
import pe.edu.uni.ProyectoColegio.exception.ResourceNotFoundException;
import pe.edu.uni.ProyectoColegio.repository.ConsultaRepository;

@Service
@RequiredArgsConstructor
public class ConsultasService {

    private static final String EMPTY_SLOT = "VACIO";

    private final ConsultaRepository consultaRepository;

    public List<Map<String, Object>> ConPagosDetallado(String fecha, int aluId) {
        validarAlumnoMatriculado(aluId);
        return consultaRepository.findPagosDetallados(fecha, aluId);
    }

    public List<Map<String, Object>> idSecAnio(String nombre, int grado, String fecha) {
        List<Map<String, Object>> secciones =
                consultaRepository.findSeccionPorNombreGradoYFecha(nombre, grado, fecha);
        if (secciones.isEmpty()) {
            throw new ResourceNotFoundException(
                    "No se encontró una sección para el grado, sección y año seleccionados.");
        }
        return secciones;
    }

    public String cronogramaPago(int aluId) {
        List<FechapagoDto> lista = pagoJSON(aluId);
        StringBuilder reporte = new StringBuilder();
        reporte.append(String.format("%-15s %-27s %-27s%n", "CUOTA", "MONTO A PAGAR", "FECHA DE PAGO"));
        reporte.append("------------------------------------------------------------------------\n");
        for (FechapagoDto elemento : lista) {
            String cuota = elemento.getCuota() == 0 ? "Matricula" : Integer.toString(elemento.getCuota());
            reporte.append(String.format("%-15s %-27s %-27s%n",
                    cuota, elemento.getMonto(), elemento.getFecha()));
        }
        reporte.append("------------------------------------------------------------------------\n");
        return reporte.toString();
    }

    public List<FechapagoDto> pagoJSON(int aluId) {
        validarAlumnoMatriculado(aluId);
        return consultaRepository.findCronogramaPagosByAlumno(aluId);
    }

    public CursosProfesorResponse cursosProfesor(int profId) {
        if (!consultaRepository.existsSeccionCursoByProfesor(profId)) {
            throw new ResourceNotFoundException("Profesor no encontrado o sin cursos asignados.");
        }
        CursosProfesorResponse response = new CursosProfesorResponse();
        response.setProfesor(consultaRepository.findProfesorInfo(profId));
        response.setClases(consultaRepository.findClasesByProfesor(profId));
        return response;
    }

    public String horario(int secId) {
        if (!consultaRepository.existsHorarioBySeccion(secId)) {
            throw new ResourceNotFoundException("La sección no existe o no tiene horario registrado.");
        }

        List<HorarioDto> lista = consultaRepository.findHorarioSlotsBySeccion(secId);
        List<HoraDto> horas = consultaRepository.findDistinctHoras();

        StringBuilder reporte = new StringBuilder();
        reporte.append(String.format("%-15s %-15s %-27s %-27s %-27s %-27s %-27s%n",
                "INICIO", "FIN", "LUNES", "MARTES", "MIERCOLES", "JUEVES", "VIERNES"));
        reporte.append("-".repeat(164)).append('\n');

        for (HoraDto hora : horas) {
            String lunes = "";
            String martes = "";
            String miercoles = "";
            String jueves = "";
            String viernes = "";

            for (HorarioDto dto : lista) {
                if (Objects.equals(hora.getInicio(), dto.getInicio())) {
                    switch (dto.getDia()) {
                        case "LUNES" -> lunes = dto.getNombre();
                        case "MARTES" -> martes = dto.getNombre();
                        case "MIERCOLES" -> miercoles = dto.getNombre();
                        case "JUEVES" -> jueves = dto.getNombre();
                        case "VIERNES" -> viernes = dto.getNombre();
                        default -> { }
                    }
                }
            }

            reporte.append(String.format("%-15s %-15s %-27s %-27s %-27s %-27s %-27s%n",
                    hora.getInicio(), hora.getFin(), lunes, martes, miercoles, jueves, viernes));

            if ("09:30:00".equals(hora.getInicio())) {
                reporte.append(String.format("%-15s %-15s %-27s %-27s %-27s %-27s %-27s%n",
                        "10:15:00", "10:30:00", "RECREO", "RECREO", "RECREO", "RECREO", "RECREO"));
            }
            if ("11:15:00".equals(hora.getInicio())) {
                reporte.append(String.format("%-15s %-15s %-27s %-27s %-27s %-27s %-27s%n",
                        "12:00:00", "12:15:00", "RECREO", "RECREO", "RECREO", "RECREO", "RECREO"));
            }
        }
        reporte.append("-".repeat(164)).append('\n');
        return reporte.toString();
    }

    public List<HorarioJsonDto> horarioJSON(int secId) {
        if (!consultaRepository.existsHorarioBySeccion(secId)) {
            throw new ResourceNotFoundException("La sección no existe o no tiene horario registrado.");
        }
        return pivotHorarios(consultaRepository.findHorarioDetalladoPorSeccion(secId));
    }

    public List<HorarioJsonDto> horarioJsonProfesor(int profId) {
        if (!consultaRepository.existsProfesor(profId)) {
            throw new ResourceNotFoundException("El profesor no existe.");
        }
        return pivotHorarios(consultaRepository.findHorarioDetalladoPorProfesor(profId));
    }

    public List<ProfesorJsonDto> ProfesorDatos(int secId) {
        if (!consultaRepository.existsHorarioBySeccion(secId)) {
            throw new ResourceNotFoundException("La sección no existe.");
        }
        return consultaRepository.findDatosProfesorPorSeccion(secId);
    }

    private void validarAlumnoMatriculado(int aluId) {
        if (!consultaRepository.existsAlumno(aluId)) {
            throw new ResourceNotFoundException("Alumno no existe.");
        }
        if (!consultaRepository.existsMatriculaByAlumno(aluId)) {
            throw new BusinessRuleException("Alumno no está matriculado.");
        }
    }

    private List<HorarioJsonDto> pivotHorarios(List<Map<String, Object>> rows) {
        Map<String, HorarioJsonDto> porFranja = new LinkedHashMap<>();
        for (Map<String, Object> row : rows) {
            String inicio = Objects.toString(row.get("inicio"), "");
            String fin = Objects.toString(row.get("fin"), "");
            String dia = Objects.toString(row.get("dia"), "");
            String curso = Objects.toString(row.get("curso"), EMPTY_SLOT);

            String key = inicio + "|" + fin;
            HorarioJsonDto dto = porFranja.computeIfAbsent(key, k ->
                    new HorarioJsonDto(inicio, fin, EMPTY_SLOT, EMPTY_SLOT, EMPTY_SLOT, EMPTY_SLOT, EMPTY_SLOT));

            switch (dia) {
                case "LUNES" -> dto.setLunes(curso);
                case "MARTES" -> dto.setMartes(curso);
                case "MIERCOLES" -> dto.setMiercoles(curso);
                case "JUEVES" -> dto.setJueves(curso);
                case "VIERNES" -> dto.setViernes(curso);
                default -> { }
            }
        }
        return new ArrayList<>(porFranja.values());
    }
}
