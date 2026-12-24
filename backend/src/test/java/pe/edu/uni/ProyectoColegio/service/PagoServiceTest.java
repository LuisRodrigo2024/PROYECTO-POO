package pe.edu.uni.ProyectoColegio.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import pe.edu.uni.ProyectoColegio.dto.PagoDto;
import pe.edu.uni.ProyectoColegio.exception.BusinessRuleException;
import pe.edu.uni.ProyectoColegio.exception.ConflictException;
import pe.edu.uni.ProyectoColegio.repository.PagoRepository;

@ExtendWith(MockitoExtension.class)
class PagoServiceTest {

    @Mock
    private PagoRepository pagoRepository;

    @InjectMocks
    private PagoService pagoService;

    @Test
    void calcularMora_onTime_returnsZero() {
        double mora = pagoService.calcularMora("2025-03-31", "2025-03-31", 400.0);
        assertThat(mora).isZero();
    }

    @Test
    void calcularMora_twoDaysLate_returnsTenPercentPenalty() {
        double mora = pagoService.calcularMora("2025-03-31", "2025-04-02", 400.0);
        assertThat(mora).isEqualTo(40.0);
    }

    @Test
    void pagoCuota_validPaymentWithLateFee_recordsPayment() {
        PagoDto request = new PagoDto(2, 1, 0, 440.0, "02/04/2025", null);
        LocalDate fechaProg = LocalDate.of(2025, 3, 31);

        when(pagoRepository.existsCronograma(2)).thenReturn(true);
        when(pagoRepository.findCronogramaFechaProg(2)).thenReturn(fechaProg);
        when(pagoRepository.findMatriculaEstadoByCronograma(2)).thenReturn(Optional.of(1));
        when(pagoRepository.existsPagoByCronograma(2)).thenReturn(false);
        when(pagoRepository.findMatriculaIdByCronograma(2)).thenReturn(1);
        when(pagoRepository.countPagosByMatricula(1)).thenReturn(1);
        when(pagoRepository.countCuotasAnteriores(1, 2)).thenReturn(1);
        when(pagoRepository.existsEmpleado(1)).thenReturn(true);
        when(pagoRepository.findMontoBaseCronograma(2)).thenReturn(400.0);

        PagoDto result = pagoService.pagoCuota(request);

        assertThat(result.getPag_pension()).isEqualTo(1);
        assertThat(result.getPag_importe()).isEqualTo(440.0);
        assertThat(result.getPag_fecha()).isEqualTo("2025-04-02");
        verify(pagoRepository).insertPago(2, 1, 1, 440.0, LocalDate.of(2025, 4, 2), fechaProg);
    }

    @Test
    void pagoCuota_outOfOrder_throwsBusinessRuleException() {
        PagoDto request = new PagoDto(3, 1, 0, 400.0, "30/04/2025", null);

        when(pagoRepository.existsCronograma(3)).thenReturn(true);
        when(pagoRepository.findCronogramaFechaProg(3)).thenReturn(LocalDate.of(2025, 4, 30));
        when(pagoRepository.findMatriculaEstadoByCronograma(3)).thenReturn(Optional.of(1));
        when(pagoRepository.existsPagoByCronograma(3)).thenReturn(false);
        when(pagoRepository.findMatriculaIdByCronograma(3)).thenReturn(1);
        when(pagoRepository.countPagosByMatricula(1)).thenReturn(0);
        when(pagoRepository.countCuotasAnteriores(1, 3)).thenReturn(2);

        assertThatThrownBy(() -> pagoService.pagoCuota(request))
                .isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void pagoCuota_alreadyPaid_throwsConflictException() {
        PagoDto request = new PagoDto(1, 1, 0, 400.0, "28/02/2025", null);

        when(pagoRepository.existsCronograma(1)).thenReturn(true);
        when(pagoRepository.findCronogramaFechaProg(1)).thenReturn(LocalDate.of(2025, 2, 28));
        when(pagoRepository.findMatriculaEstadoByCronograma(1)).thenReturn(Optional.of(1));
        when(pagoRepository.existsPagoByCronograma(1)).thenReturn(true);

        assertThatThrownBy(() -> pagoService.pagoCuota(request))
                .isInstanceOf(ConflictException.class);
    }
}
