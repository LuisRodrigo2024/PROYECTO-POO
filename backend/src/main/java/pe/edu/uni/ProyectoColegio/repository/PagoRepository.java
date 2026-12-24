package pe.edu.uni.ProyectoColegio.repository;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class PagoRepository {

    private final JdbcTemplate jdbcTemplate;

    public boolean existsCronograma(int croId) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM CRONOGRAMA_PAGO WHERE cro_id = ?", Integer.class, croId);
        return count != null && count > 0;
    }

    public LocalDate findCronogramaFechaProg(int croId) {
        Timestamp ts = jdbcTemplate.queryForObject(
                "SELECT cro_fecha_prog FROM CRONOGRAMA_PAGO WHERE cro_id = ?", Timestamp.class, croId);
        return ts != null ? ts.toLocalDateTime().toLocalDate() : null;
    }

    public Optional<Integer> findMatriculaEstadoByCronograma(int croId) {
        String sql = """
                SELECT m.mat_estado
                FROM MATRICULA m
                JOIN CRONOGRAMA_PAGO c ON m.mat_id = c.mat_id
                WHERE c.cro_id = ?
                """;
        Integer estado = jdbcTemplate.queryForObject(sql, Integer.class, croId);
        return Optional.ofNullable(estado);
    }

    public boolean existsPagoByCronograma(int croId) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM PAGO WHERE cro_id = ?", Integer.class, croId);
        return count != null && count > 0;
    }

    public int findMatriculaIdByCronograma(int croId) {
        Integer matId = jdbcTemplate.queryForObject(
                "SELECT mat_id FROM CRONOGRAMA_PAGO WHERE cro_id = ?", Integer.class, croId);
        return matId != null ? matId : 0;
    }

    public int countPagosByMatricula(int matId) {
        String sql = """
                SELECT COUNT(*)
                FROM PAGO p
                JOIN CRONOGRAMA_PAGO c ON p.cro_id = c.cro_id
                WHERE c.mat_id = ?
                """;
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, matId);
        return count != null ? count : 0;
    }

    public int countCuotasAnteriores(int matId, int croId) {
        String sql = """
                SELECT COUNT(*)
                FROM CRONOGRAMA_PAGO
                WHERE mat_id = ? AND cro_id < ?
                """;
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, matId, croId);
        return count != null ? count : 0;
    }

    public boolean existsEmpleado(int empId) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM EMPLEADO WHERE emp_id = ?", Integer.class, empId);
        return count != null && count > 0;
    }

    public double findMontoBaseCronograma(int croId) {
        Double monto = jdbcTemplate.queryForObject(
                "SELECT cro_monto FROM CRONOGRAMA_PAGO WHERE cro_id = ?", Double.class, croId);
        return monto != null ? monto : 0.0;
    }

    public void insertPago(int croId, int empId, int pension, double importe, LocalDate fechaPago, LocalDate fechaProg) {
        String sql = """
                INSERT INTO PAGO (cro_id, emp_id, pag_pension, pag_importe, pag_fecha, pag_fecha_prog)
                VALUES (?, ?, ?, ?, ?, ?)
                """;
        jdbcTemplate.update(
                sql,
                croId,
                empId,
                pension,
                importe,
                Timestamp.valueOf(fechaPago.atStartOfDay()),
                Timestamp.valueOf(fechaProg.atStartOfDay()));
    }
}
