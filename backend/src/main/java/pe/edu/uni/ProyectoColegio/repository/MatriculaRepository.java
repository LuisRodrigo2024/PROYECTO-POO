package pe.edu.uni.ProyectoColegio.repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class MatriculaRepository {

    private final JdbcTemplate jdbcTemplate;

    public boolean existsSeccion(int secId) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM SECCION WHERE sec_id = ?", Integer.class, secId);
        return count != null && count > 0;
    }

    public Integer findVacantesDisponibles(int secId) {
        return jdbcTemplate.queryForObject(
                "SELECT sec_vacantes - sec_matriculados FROM SECCION WHERE sec_id = ?",
                Integer.class, secId);
    }

    public boolean existsAlumno(int aluId) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM ALUMNO WHERE alu_id = ?", Integer.class, aluId);
        return count != null && count > 0;
    }

    public boolean existsMatriculaEnSeccion(int aluId, int secId) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM MATRICULA WHERE alu_id = ? AND sec_id = ?",
                Integer.class, aluId, secId);
        return count != null && count > 0;
    }

    public boolean existsEmpleado(int empId) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM EMPLEADO WHERE emp_id = ?", Integer.class, empId);
        return count != null && count > 0;
    }

    public int countMatriculasAlumno(int aluId) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM MATRICULA WHERE alu_id = ?", Integer.class, aluId);
        return count != null ? count : 0;
    }

    public boolean isSeccionCompatibleConUltimoGrado(int aluId, int secId) {
        String sql = """
                WITH GradoAnterior AS (
                    SELECT TOP 1 S.grad_id
                    FROM MATRICULA M
                    JOIN SECCION S ON M.sec_id = S.sec_id
                    WHERE M.alu_id = ?
                    ORDER BY M.mat_fecha DESC
                )
                SELECT COUNT(*)
                FROM SECCION S
                JOIN GradoAnterior GA ON S.grad_id = GA.grad_id OR S.grad_id = GA.grad_id + 1
                WHERE S.sec_id = ?
                """;
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, aluId, secId);
        return count != null && count > 0;
    }

    public boolean existsMatriculaEnMismoAnio(int aluId, int secId) {
        String sql = """
                SELECT COUNT(*)
                FROM MATRICULA M
                JOIN SECCION S ON M.sec_id = S.sec_id
                JOIN ANIO A ON S.anio_id = A.anio_id
                WHERE M.alu_id = ?
                  AND A.anio_id = (SELECT anio_id FROM SECCION WHERE sec_id = ?)
                """;
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, aluId, secId);
        return count != null && count > 0;
    }

    public boolean matchesSeccionAnio(int secId, LocalDate fecha) {
        String sql = """
                SELECT COUNT(*)
                FROM SECCION S
                JOIN ANIO A ON S.anio_id = A.anio_id
                WHERE S.sec_id = ?
                  AND ? BETWEEN YEAR(A.anio_inicio) AND YEAR(A.anio_fin)
                """;
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, secId, fecha.getYear());
        return count != null && count > 0;
    }

    public double findMensualidadBase() {
        Double precio = jdbcTemplate.queryForObject("SELECT TOP 1 mensualidad FROM PRECIO", Double.class);
        return precio != null ? precio : 0.0;
    }

    public int insertMatricula(int aluId, int secId, int empId, String matTipo, LocalDateTime matFecha, int matEstado) {
        String sql = """
                INSERT INTO MATRICULA (alu_id, sec_id, emp_id, mat_tipo, mat_fecha, mat_estado)
                VALUES (?, ?, ?, ?, ?, ?)
                """;
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, aluId);
            ps.setInt(2, secId);
            ps.setInt(3, empId);
            ps.setString(4, matTipo);
            ps.setTimestamp(5, Timestamp.valueOf(matFecha));
            ps.setInt(6, matEstado);
            return ps;
        }, keyHolder);
        return Objects.requireNonNull(keyHolder.getKey(), "No se pudo obtener el ID de matrícula generado").intValue();
    }

    public int incrementarMatriculadosYReducirVacantes(int secId) {
        String sql = """
                UPDATE SECCION
                SET sec_matriculados = sec_matriculados + 1,
                    sec_vacantes = sec_vacantes - 1
                WHERE sec_id = ?
                """;
        return jdbcTemplate.update(sql, secId);
    }

    public void insertCronogramaPago(int matId, int tipoPagoId, double monto, LocalDate fechaProg) {
        String sql = """
                INSERT INTO CRONOGRAMA_PAGO (mat_id, tipo_pago_id, cro_monto, cro_fecha_prog)
                VALUES (?, ?, ?, ?)
                """;
        jdbcTemplate.update(sql, matId, tipoPagoId, monto, Timestamp.valueOf(fechaProg.atStartOfDay()));
    }
}
