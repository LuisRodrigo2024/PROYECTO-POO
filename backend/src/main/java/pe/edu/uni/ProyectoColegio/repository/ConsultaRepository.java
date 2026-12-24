package pe.edu.uni.ProyectoColegio.repository;

import java.util.List;
import java.util.Map;

import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import lombok.RequiredArgsConstructor;
import pe.edu.uni.ProyectoColegio.dto.ClasesDto;
import pe.edu.uni.ProyectoColegio.dto.FechapagoDto;
import pe.edu.uni.ProyectoColegio.dto.HoraDto;
import pe.edu.uni.ProyectoColegio.dto.HorarioDto;
import pe.edu.uni.ProyectoColegio.dto.ProfesorDto;
import pe.edu.uni.ProyectoColegio.dto.ProfesorJsonDto;

@Repository
@RequiredArgsConstructor
public class ConsultaRepository {

    private final JdbcTemplate jdbcTemplate;

    public boolean existsAlumno(int aluId) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM ALUMNO WHERE alu_id = ?", Integer.class, aluId);
        return count != null && count > 0;
    }

    public boolean existsMatriculaByAlumno(int aluId) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM MATRICULA WHERE alu_id = ?", Integer.class, aluId);
        return count != null && count > 0;
    }

    public boolean existsHorarioBySeccion(int secId) {
        String sql = """
                SELECT COUNT(h.hor_id)
                FROM HORARIO h
                JOIN SECCION_CURSO s ON h.asig_id = s.asig_id
                WHERE s.sec_id = ?
                """;
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, secId);
        return count != null && count > 0;
    }

    public boolean existsProfesor(int profId) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM PROFESOR WHERE prof_id = ?", Integer.class, profId);
        return count != null && count > 0;
    }

    public boolean existsSeccionCursoByProfesor(int profId) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(prof_id) FROM SECCION_CURSO WHERE prof_id = ?", Integer.class, profId);
        return count != null && count > 0;
    }

    public List<Map<String, Object>> findPagosDetallados(String fechaDdMmYyyy, int aluId) {
        String sql = """
                SELECT
                    CP.cro_id AS cro_id,
                    CASE
                        WHEN CP.tipo_pago_id = 1 THEN 'MATRÍCULA'
                        WHEN CP.tipo_pago_id = 2 THEN 'PENSIÓN'
                        ELSE 'OTRO'
                    END AS concepto,
                    CP.cro_monto AS monto_base,
                    CASE
                        WHEN P.pag_id IS NOT NULL THEN P.pag_importe - CP.cro_monto
                        ELSE
                            CASE
                                WHEN DATEDIFF(DAY, CP.cro_fecha_prog, CONVERT(DATE, ?, 103)) > 0 THEN
                                    DATEDIFF(DAY, CP.cro_fecha_prog, CONVERT(DATE, ?, 103)) * 0.05 * CP.cro_monto
                                ELSE 0
                            END
                    END AS mora,
                    CASE
                        WHEN P.pag_id IS NOT NULL THEN P.pag_importe
                        ELSE
                            CP.cro_monto +
                            CASE
                                WHEN DATEDIFF(DAY, CP.cro_fecha_prog, CONVERT(DATE, ?, 103)) > 0 THEN
                                    DATEDIFF(DAY, CP.cro_fecha_prog, CONVERT(DATE, ?, 103)) * 0.05 * CP.cro_monto
                                ELSE 0
                            END
                    END AS monto_total,
                    CASE
                        WHEN P.pag_id IS NOT NULL THEN 'PAGADO'
                        ELSE 'PENDIENTE'
                    END AS estado,
                    FORMAT(CP.cro_fecha_prog, 'dd/MM/yyyy') AS fecha_limite
                FROM CRONOGRAMA_PAGO CP
                LEFT JOIN PAGO P ON CP.cro_id = P.cro_id
                INNER JOIN MATRICULA M ON CP.mat_id = M.mat_id
                WHERE M.alu_id = ?
                  AND YEAR(CP.cro_fecha_prog) = YEAR(CONVERT(DATE, ?, 103))
                ORDER BY CP.cro_fecha_prog ASC, CP.cro_id ASC
                """;
        return jdbcTemplate.queryForList(sql, fechaDdMmYyyy, fechaDdMmYyyy, fechaDdMmYyyy, fechaDdMmYyyy, aluId, fechaDdMmYyyy);
    }

    public List<Map<String, Object>> findSeccionPorNombreGradoYFecha(String nombre, int grado, String fechaDdMmYyyy) {
        String sql = """
                SELECT
                    S.sec_id AS sec_id,
                    S.sec_nombre AS sec_nombre
                FROM SECCION S
                WHERE S.sec_nombre = ?
                  AND S.grad_id = ?
                  AND S.anio_id = YEAR(CONVERT(DATE, ?, 103))
                """;
        return jdbcTemplate.queryForList(sql, nombre, grado, fechaDdMmYyyy);
    }

    public List<FechapagoDto> findCronogramaPagosByAlumno(int aluId) {
        String sql = """
                SELECT
                    c.cro_monto AS mensualidad,
                    c.cro_fecha_prog AS fecha
                FROM CRONOGRAMA_PAGO c
                JOIN MATRICULA m ON c.mat_id = m.mat_id
                WHERE m.alu_id = ?
                ORDER BY c.cro_fecha_prog ASC, c.cro_id ASC
                """;
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(sql, aluId);
        java.util.ArrayList<FechapagoDto> result = new java.util.ArrayList<>(rows.size());
        int index = 0;
        for (Map<String, Object> row : rows) {
            FechapagoDto dto = new FechapagoDto();
            dto.setCuota(index++);
            dto.setMonto(Double.parseDouble(row.get("mensualidad").toString()));
            dto.setFecha(row.get("fecha").toString());
            result.add(dto);
        }
        return result;
    }

    public ProfesorDto findProfesorInfo(int profId) {
        String sql = """
                SELECT
                    CONCAT(prof_apellido, ', ', prof_nombre) AS profesor,
                    prof_dni AS dni,
                    prof_email AS email,
                    prof_telefono AS telefono
                FROM PROFESOR
                WHERE prof_id = ?
                """;
        return jdbcTemplate.queryForObject(sql, new BeanPropertyRowMapper<>(ProfesorDto.class), profId);
    }

    public List<ClasesDto> findClasesByProfesor(int profId) {
        String sql = """
                SELECT
                    CONCAT(a.grad_id, a.sec_nombre) AS seccion,
                    c.cur_nombre AS curso
                FROM SECCION_CURSO s
                JOIN CURSO c ON s.cur_id = c.cur_id
                JOIN SECCION a ON a.sec_id = s.sec_id
                WHERE s.prof_id = ?
                """;
        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            ClasesDto dto = new ClasesDto();
            dto.setSeccion(rs.getString("seccion"));
            dto.setCurso(rs.getString("curso"));
            return dto;
        }, profId);
    }

    public List<HorarioDto> findHorarioSlotsBySeccion(int secId) {
        String sql = """
                SELECT
                    CONVERT(VARCHAR(8), h.hor_inicio, 108) AS inicio,
                    h.hor_dia AS dia,
                    c.cur_nombre AS nombre
                FROM HORARIO h
                JOIN SECCION_CURSO s ON h.asig_id = s.asig_id
                JOIN CURSO c ON c.cur_id = s.cur_id
                WHERE s.sec_id = ?
                ORDER BY h.hor_inicio ASC
                """;
        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            HorarioDto dto = new HorarioDto();
            dto.setInicio(rs.getString("inicio"));
            dto.setDia(rs.getString("dia"));
            dto.setNombre(rs.getString("nombre"));
            return dto;
        }, secId);
    }

    public List<HoraDto> findDistinctHoras() {
        String sql = """
                SELECT
                    CONVERT(VARCHAR(8), hor_inicio, 108) AS inicio,
                    CONVERT(VARCHAR(8), hor_fin, 108) AS fin
                FROM HORARIO
                GROUP BY
                    CONVERT(VARCHAR(8), hor_inicio, 108),
                    CONVERT(VARCHAR(8), hor_fin, 108)
                ORDER BY inicio ASC
                """;
        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            HoraDto dto = new HoraDto();
            dto.setInicio(rs.getString("inicio"));
            dto.setFin(rs.getString("fin"));
            return dto;
        });
    }

    public List<Map<String, Object>> findHorarioDetalladoPorSeccion(int secId) {
        String sql = """
                SELECT
                    CONVERT(VARCHAR(8), h.hor_inicio, 108) AS inicio,
                    CONVERT(VARCHAR(8), h.hor_fin, 108) AS fin,
                    h.hor_dia AS dia,
                    c.cur_nombre AS curso
                FROM HORARIO h
                JOIN SECCION_CURSO s ON h.asig_id = s.asig_id
                JOIN CURSO c ON s.cur_id = c.cur_id
                WHERE s.sec_id = ?
                ORDER BY h.hor_inicio ASC
                """;
        return jdbcTemplate.queryForList(sql, secId);
    }

    public List<Map<String, Object>> findHorarioDetalladoPorProfesor(int profId) {
        String sql = """
                SELECT
                    CONVERT(VARCHAR(8), h.hor_inicio, 108) AS inicio,
                    CONVERT(VARCHAR(8), h.hor_fin, 108) AS fin,
                    h.hor_dia AS dia,
                    c.cur_nombre AS curso
                FROM HORARIO h
                JOIN SECCION_CURSO sc ON h.asig_id = sc.asig_id
                JOIN CURSO c ON sc.cur_id = c.cur_id
                WHERE sc.prof_id = ?
                ORDER BY h.hor_inicio ASC
                """;
        return jdbcTemplate.queryForList(sql, profId);
    }

    public List<ProfesorJsonDto> findDatosProfesorPorSeccion(int secId) {
        String sql = """
                SELECT
                    c.cur_nombre AS curso,
                    CONCAT(p.prof_nombre, ' ', p.prof_apellido) AS profesor
                FROM SECCION_CURSO sc
                JOIN PROFESOR p ON sc.prof_id = p.prof_id
                JOIN CURSO c ON sc.cur_id = c.cur_id
                WHERE sc.sec_id = ?
                ORDER BY c.cur_nombre ASC
                """;
        return jdbcTemplate.query(sql, (rs, rowNum) ->
                new ProfesorJsonDto(rs.getString("curso"), rs.getString("profesor")), secId);
    }
}
