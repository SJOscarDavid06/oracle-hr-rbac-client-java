package dao;

import db.Database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Ejecución común de consultas parametrizadas.
 */
final class QueryRows {

    /** Convierte la fila actual del ResultSet en un objeto. */
    interface RowMapper<T> {
        T map(ResultSet rs) throws SQLException;
    }

    private QueryRows() {
    }

    static <T> List<T> query(Database database, String sql, List<?> parameters, RowMapper<T> mapper)
            throws SQLException {
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            for (int i = 0; i < parameters.size(); i++) {
                statement.setObject(i + 1, parameters.get(i));
            }
            try (ResultSet rs = statement.executeQuery()) {
                List<T> rows = new ArrayList<>();
                while (rs.next()) {
                    rows.add(mapper.map(rs));
                }
                return rows;
            }
        }
    }

    /** Fila genérica para cargar directamente en un modelo de tabla. */
    static List<Object[]> table(Database database, String sql, List<?> parameters) throws SQLException {
        return query(database, sql, parameters, rs -> {
            Object[] row = new Object[rs.getMetaData().getColumnCount()];
            for (int i = 0; i < row.length; i++) {
                row[i] = rs.getObject(i + 1);
                if (row[i] instanceof java.sql.Timestamp timestamp) {
                    // Las columnas DATE de HR se muestran sin hora
                    row[i] = timestamp.toLocalDateTime().toLocalDate();
                }
            }
            return row;
        });
    }
}
