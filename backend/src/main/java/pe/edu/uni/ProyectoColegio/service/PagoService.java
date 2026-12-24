package pe.edu.uni.ProyectoColegio.service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.time.temporal.ChronoUnit;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import pe.edu.uni.ProyectoColegio.dto.PagoDto;
import pe.edu.uni.ProyectoColegio.exception.BusinessRuleException;
import pe.edu.uni.ProyectoColegio.exception.ConflictException;
import pe.edu.uni.ProyectoColegio.exception.ResourceNotFoundException;
import pe.edu.uni.ProyectoColegio.repository.PagoRepository;

@Service
@RequiredArgsConstructor
public class PagoService {

    private static final double TASA_MORA_DIARIA = 0.05;
    private static final double TOLERANCIA_IMPORTE = 0.01;
    private static final DateTimeFormatter INPUT_FORMAT =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);
    private static final DateTimeFormatter ISO_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private final PagoRepository pagoRepository;

    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public PagoDto pagoCuota(PagoDto dto) {
        int croId = dto.getCro_id();

        if (!pagoRepository.existsCronograma(croId)) {
            throw new ResourceNotFoundException("El ID del cronograma no existe.");
        }

        LocalDate fechaPago = parsearFecha(dto.getPag_fecha());
        LocalDate fechaProg = pagoRepository.findCronogramaFechaProg(croId);
        if (fechaProg == null) {
            throw new ResourceNotFoundException("No se encontró la fecha programada del cronograma.");
        }

        if (fechaPago.getYear() != fechaProg.getYear()) {
            throw new BusinessRuleException("La fecha no corresponde al año programado.");
        }

        int estadoMatricula = pagoRepository.findMatriculaEstadoByCronograma(croId)
                .orElseThrow(() -> new ResourceNotFoundException("La matrícula asociada no existe."));
        if (estadoMatricula != 1) {
            throw new ConflictException("La matrícula no se encuentra activa.");
        }

        if (pagoRepository.existsPagoByCronograma(croId)) {
            throw new ConflictException("El pago ya se ha realizado.");
        }

        int matId = pagoRepository.findMatriculaIdByCronograma(croId);
        int pagosRealizados = pagoRepository.countPagosByMatricula(matId);
        int numeroCuota = pagoRepository.countCuotasAnteriores(matId, croId);
        if (numeroCuota != pagosRealizados) {
            throw new BusinessRuleException("El pago de las cuotas debe realizarse en orden.");
        }

        if (!pagoRepository.existsEmpleado(dto.getEmp_id())) {
            throw new ResourceNotFoundException("El ID del empleado no existe.");
        }

        double montoBase = pagoRepository.findMontoBaseCronograma(croId);
        double mora = calcularMora(fechaProg, fechaPago, montoBase);
        double totalEsperado = Math.round((montoBase + mora) * 100.0) / 100.0;

        if (Math.abs(totalEsperado - dto.getPag_importe()) > TOLERANCIA_IMPORTE) {
            throw new BusinessRuleException(
                    String.format("El importe no es correcto. Monto esperado: %.2f", totalEsperado));
        }

        pagoRepository.insertPago(croId, dto.getEmp_id(), numeroCuota, totalEsperado, fechaPago, fechaProg);

        dto.setPag_pension(numeroCuota);
        dto.setPag_importe(totalEsperado);
        dto.setPag_fecha(fechaPago.format(ISO_FORMAT));
        dto.setPag_fecha_prog(fechaProg.format(ISO_FORMAT));
        return dto;
    }

    public double calcularMora(LocalDate fechaProg, LocalDate fechaActual, double costoBase) {
        if (fechaActual.isAfter(fechaProg)) {
            long diasDiferencia = ChronoUnit.DAYS.between(fechaProg, fechaActual);
            return Math.round(diasDiferencia * TASA_MORA_DIARIA * costoBase * 100.0) / 100.0;
        }
        return 0.0;
    }

    public double calcularMora(String fechaProg, String fechaActual, double costoBase) {
        return calcularMora(
                LocalDate.parse(fechaProg, ISO_FORMAT),
                LocalDate.parse(fechaActual, ISO_FORMAT),
                costoBase);
    }

    public LocalDate parsearFecha(String fecha) {
        if (fecha == null || fecha.isBlank()) {
            throw new BusinessRuleException("La fecha de pago es obligatoria.");
        }
        try {
            return LocalDate.parse(fecha.trim(), INPUT_FORMAT);
        } catch (DateTimeParseException ex) {
            throw new BusinessRuleException("Formato de fecha inválido. Debe ser dd/MM/yyyy: " + fecha);
        }
    }
}
