package pe.edu.uni.ProyectoColegio.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class AuthRepository {

    private final JdbcTemplate jdbcTemplate;

    public record AccountRecord(
            int codigo,
            String usuario,
            String apellido,
            String nombre,
            String claveHash,
            int posicion,
            String rol) {
    }

    public Optional<AccountRecord> findAccountByUsername(String usuario) {
        String sql = """
                SELECT emp_id AS codigo, emp_usuario AS usuario, emp_apellido AS apellido,
                       emp_nombre AS nombre, emp_clave AS clave_hash, 1 AS posicion, 'EMPLEADO' AS rol
                FROM EMPLEADO
                WHERE emp_usuario = ?
                UNION ALL
                SELECT prof_id AS codigo, prof_usuario AS usuario, prof_apellido AS apellido,
                       prof_nombre AS nombre, prof_clave AS clave_hash, 2 AS posicion, 'PROFESOR' AS rol
                FROM PROFESOR
                WHERE prof_usuario = ?
                """;

        List<AccountRecord> rows = jdbcTemplate.query(sql, (rs, rowNum) -> new AccountRecord(
                rs.getInt("codigo"),
                rs.getString("usuario"),
                rs.getString("apellido"),
                rs.getString("nombre"),
                rs.getString("clave_hash"),
                rs.getInt("posicion"),
                rs.getString("rol")), usuario, usuario);

        return rows.stream().findFirst();
    }

    public Optional<String> findUserTypeByDniAndEmail(String dni, String email) {
        String sql = """
                SELECT CASE
                    WHEN EXISTS (SELECT 1 FROM EMPLEADO WHERE emp_dni = ? AND emp_email = ?) THEN 'EMPLEADO'
                    WHEN EXISTS (SELECT 1 FROM PROFESOR WHERE prof_dni = ? AND prof_email = ?) THEN 'PROFESOR'
                    ELSE NULL
                END
                """;
        String tipo = jdbcTemplate.queryForObject(sql, String.class, dni, email, dni, email);
        return Optional.ofNullable(tipo);
    }

    public int updatePassword(String tipoUsuario, String dni, String email, String encodedPassword) {
        String sql;
        if ("EMPLEADO".equals(tipoUsuario)) {
            sql = "UPDATE EMPLEADO SET emp_clave = ? WHERE emp_dni = ? AND emp_email = ?";
        } else if ("PROFESOR".equals(tipoUsuario)) {
            sql = "UPDATE PROFESOR SET prof_clave = ? WHERE prof_dni = ? AND prof_email = ?";
        } else {
            throw new IllegalArgumentException("Tipo de usuario no soportado: " + tipoUsuario);
        }
        return jdbcTemplate.update(sql, encodedPassword, dni, email);
    }
}
