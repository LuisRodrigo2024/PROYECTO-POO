package pe.edu.uni.ProyectoColegio.repository;

import java.util.List;
import java.util.Map;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class HorarioRepository {

    private final JdbcTemplate jdbcTemplate;

    public boolean existsSeccion(int secId) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM SECCION WHERE sec_id = ?", Integer.class, secId);
        return count != null && count > 0;
    }

    public boolean existsProfesor(int profId) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM PROFESOR WHERE prof_id = ?", Integer.class, profId);
        return count != null && count > 0;
    }

    public List<Map<String, Object>> findHorarioBySeccion(int secId) {
        String sql = """
                SELECT
                    h.hor_dia,
                    h.hor_inicio,
                    h.hor_fin,
                    sc.cur_id,
                    c.cur_nombre
                FROM SECCION_CURSO sc
                JOIN HORARIO h ON sc.asig_id = h.asig_id
                JOIN CURSO c ON c.cur_id = sc.cur_id
                WHERE sc.sec_id = ?
                ORDER BY
                    CASE h.hor_dia
                        WHEN 'LUNES' THEN 1
                        WHEN 'MARTES' THEN 2
                        WHEN 'MIERCOLES' THEN 3
                        WHEN 'JUEVES' THEN 4
                        WHEN 'VIERNES' THEN 5
                        ELSE 6
                    END,
                    h.hor_inicio,
                    c.cur_nombre
                """;
        return jdbcTemplate.queryForList(sql, secId);
    }

    public List<Map<String, Object>> findHorarioByProfesor(int profId) {
        String sql = """
                SELECT
                    h.hor_dia,
                    h.hor_inicio,
                    h.hor_fin,
                    sc.cur_id,
                    c.cur_nombre
                FROM SECCION_CURSO sc
                JOIN HORARIO h ON sc.asig_id = h.asig_id
                JOIN CURSO c ON c.cur_id = sc.cur_id
                WHERE sc.prof_id = ?
                ORDER BY
                    CASE h.hor_dia
                        WHEN 'LUNES' THEN 1
                        WHEN 'MARTES' THEN 2
                        WHEN 'MIERCOLES' THEN 3
                        WHEN 'JUEVES' THEN 4
                        WHEN 'VIERNES' THEN 5
                        ELSE 6
                    END,
                    h.hor_inicio,
                    c.cur_nombre
                """;
        return jdbcTemplate.queryForList(sql, profId);
    }
}
