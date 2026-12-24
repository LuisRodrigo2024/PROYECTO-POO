package pe.edu.uni.ProyectoColegio.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import pe.edu.uni.ProyectoColegio.dto.MatriculaDto;
import pe.edu.uni.ProyectoColegio.exception.BusinessRuleException;
import pe.edu.uni.ProyectoColegio.exception.ConflictException;
import pe.edu.uni.ProyectoColegio.exception.ResourceNotFoundException;
import pe.edu.uni.ProyectoColegio.repository.MatriculaRepository;

@Service
@RequiredArgsConstructor
public class MatriculaService {

    private static final Set<String> TIPOS_VALIDOS = Set.of("BECA", "REGULAR", "MEDIABECA");
    private static final DateTimeFormatter INPUT_FORMAT =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);
    private static final DateTimeFormatter OUTPUT_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private final MatriculaRepository matriculaRepository;

    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public MatriculaDto proc_Matricula(MatriculaDto bean) {
        int aluId = bean.getAlu_id();
        int secId = bean.getSec_id();
        int empId = bean.getEmp_id();

        if (!matriculaRepository.existsSeccion(secId)) {
            throw new ResourceNotFoundException("La sección no existe.");
        }

        Integer vacantes = matriculaRepository.findVacantesDisponibles(secId);
        if (vacantes == null || vacantes <= 0) {
            throw new ConflictException("No hay vacantes disponibles en esta sección.");
        }

        if (!matriculaRepository.existsAlumno(aluId)) {
            throw new ResourceNotFoundException("El alumno no existe.");
        }

        if (matriculaRepository.existsMatriculaEnSeccion(aluId, secId)) {
            throw new ConflictException(
                    "El alumno ya se encuentra matriculado en la sección de ID: " + secId);
        }

        if (!matriculaRepository.existsEmpleado(empId)) {
            throw new ResourceNotFoundException("El empleado no existe.");
        }

        String matTipo = validarTipo(bean.getMat_tipo());
        LocalDate fechaMatricula = parsearYValidarFecha(bean.getMat_fecha());

        if (!matriculaRepository.matchesSeccionAnio(secId, fechaMatricula)) {
            throw new BusinessRuleException(
                    "El año de la fecha de matrícula no coincide con el año de la sección seleccionada.");
        }

        if (matriculaRepository.countMatriculasAlumno(aluId) > 0) {
            if (!matriculaRepository.isSeccionCompatibleConUltimoGrado(aluId, secId)) {
                throw new BusinessRuleException(
                        "El alumno solo puede matricularse en el último grado cursado o el inmediato superior.");
            }
            if (matriculaRepository.existsMatriculaEnMismoAnio(aluId, secId)) {
                throw new ConflictException(
                        "El alumno ya está matriculado en otro grado o sección en este año académico.");
            }
        }

        int matEstado = 1;
        LocalDateTime fechaHora = fechaMatricula.atStartOfDay();
        int matId = matriculaRepository.insertMatricula(aluId, secId, empId, matTipo, fechaHora, matEstado);

        int updated = matriculaRepository.incrementarMatriculadosYReducirVacantes(secId);
        if (updated != 1) {
            throw new ResourceNotFoundException("La sección de ID " + secId + " no existe.");
        }

        double costo = calcularCostoPorTipo(matTipo);
        generarCronogramaPagos(matId, fechaMatricula.getYear(), costo);

        bean.setMat_id(matId);
        bean.setMat_tipo(matTipo);
        bean.setMat_fecha(fechaMatricula.format(OUTPUT_FORMAT));
        bean.setMat_estado(String.valueOf(matEstado));
        return bean;
    }

    public String validarTipo(String matTipo) {
        if (matTipo == null || matTipo.isBlank()) {
            throw new BusinessRuleException("El tipo de matrícula es obligatorio.");
        }
        String tipoNormalizado = matTipo.trim().toUpperCase();
        if (!TIPOS_VALIDOS.contains(tipoNormalizado)) {
            throw new BusinessRuleException("El tipo de matrícula debe ser BECA, REGULAR o MEDIABECA.");
        }
        return tipoNormalizado;
    }

    public LocalDate parsearYValidarFecha(String matFecha) {
        if (matFecha == null || matFecha.isBlank()) {
            throw new BusinessRuleException("La fecha de matrícula es obligatoria.");
        }
        LocalDate fecha;
        try {
            fecha = LocalDate.parse(matFecha.trim(), INPUT_FORMAT);
        } catch (DateTimeParseException ex) {
            throw new BusinessRuleException("La fecha debe tener el formato dd/MM/yyyy y ser válida.");
        }

        int mes = fecha.getMonthValue();
        if (mes != 1 && mes != 2) {
            throw new BusinessRuleException("La fecha de matrícula debe corresponder a enero o febrero.");
        }
        return fecha;
    }

    public double calcularCostoPorTipo(String matTipoNormalizado) {
        double precioBase = matriculaRepository.findMensualidadBase();
        return switch (matTipoNormalizado) {
            case "BECA" -> 0.0;
            case "MEDIABECA" -> Math.round(precioBase * 0.5 * 100.0) / 100.0;
            case "REGULAR" -> precioBase;
            default -> throw new BusinessRuleException("Tipo de matrícula no válido: " + matTipoNormalizado);
        };
    }

    private void generarCronogramaPagos(int matId, int anio, double montoMensual) {
        LocalDate fechaMatricula = YearMonth.of(anio, 2).atEndOfMonth();
        matriculaRepository.insertCronogramaPago(matId, 1, montoMensual, fechaMatricula);

        for (int mes = 3; mes <= 12; mes++) {
            LocalDate fechaVencimiento = (mes == 12)
                    ? LocalDate.of(anio, 12, 15)
                    : YearMonth.of(anio, mes).atEndOfMonth();
            matriculaRepository.insertCronogramaPago(matId, 2, montoMensual, fechaVencimiento);
        }
    }
}
