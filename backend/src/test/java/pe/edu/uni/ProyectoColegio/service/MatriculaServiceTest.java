package pe.edu.uni.ProyectoColegio.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import pe.edu.uni.ProyectoColegio.dto.MatriculaDto;
import pe.edu.uni.ProyectoColegio.exception.BusinessRuleException;
import pe.edu.uni.ProyectoColegio.exception.ConflictException;
import pe.edu.uni.ProyectoColegio.repository.MatriculaRepository;

@ExtendWith(MockitoExtension.class)
class MatriculaServiceTest {

    @Mock
    private MatriculaRepository matriculaRepository;

    @InjectMocks
    private MatriculaService matriculaService;

    @Test
    void procMatricula_validNewStudent_createsEnrollmentAnd11Installments() {
        MatriculaDto request = new MatriculaDto(0, 4, 13, 1, "mediabeca", "15/01/2025", null);

        when(matriculaRepository.existsSeccion(13)).thenReturn(true);
        when(matriculaRepository.findVacantesDisponibles(13)).thenReturn(20);
        when(matriculaRepository.existsAlumno(4)).thenReturn(true);
        when(matriculaRepository.existsMatriculaEnSeccion(4, 13)).thenReturn(false);
        when(matriculaRepository.existsEmpleado(1)).thenReturn(true);
        when(matriculaRepository.matchesSeccionAnio(eq(13), any(LocalDate.class))).thenReturn(true);
        when(matriculaRepository.countMatriculasAlumno(4)).thenReturn(0);
        when(matriculaRepository.insertMatricula(eq(4), eq(13), eq(1), eq("MEDIABECA"), any(), eq(1))).thenReturn(10);
        when(matriculaRepository.incrementarMatriculadosYReducirVacantes(13)).thenReturn(1);
        when(matriculaRepository.findMensualidadBase()).thenReturn(400.0);

        MatriculaDto result = matriculaService.proc_Matricula(request);

        assertThat(result.getMat_id()).isEqualTo(10);
        assertThat(result.getMat_tipo()).isEqualTo("MEDIABECA");
        assertThat(result.getMat_fecha()).isEqualTo("2025-01-15");
        assertThat(result.getMat_estado()).isEqualTo("1");
        verify(matriculaRepository, times(11)).insertCronogramaPago(eq(10), anyInt(), eq(200.0), any(LocalDate.class));
    }

    @Test
    void procMatricula_noVacancies_throwsConflictException() {
        MatriculaDto request = new MatriculaDto(0, 4, 13, 1, "REGULAR", "15/01/2025", null);
        when(matriculaRepository.existsSeccion(13)).thenReturn(true);
        when(matriculaRepository.findVacantesDisponibles(13)).thenReturn(0);

        assertThatThrownBy(() -> matriculaService.proc_Matricula(request))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void parsearYValidarFecha_monthOutsideJanFeb_throwsBusinessRuleException() {
        assertThatThrownBy(() -> matriculaService.parsearYValidarFecha("10/03/2025"))
                .isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void calcularCostoPorTipo_appliesBenefitDiscountsCorrectly() {
        when(matriculaRepository.findMensualidadBase()).thenReturn(400.0);

        assertThat(matriculaService.calcularCostoPorTipo("BECA")).isZero();
        assertThat(matriculaService.calcularCostoPorTipo("MEDIABECA")).isEqualTo(200.0);
        assertThat(matriculaService.calcularCostoPorTipo("REGULAR")).isEqualTo(400.0);
    }
}
