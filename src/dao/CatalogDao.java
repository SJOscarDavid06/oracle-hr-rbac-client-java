package dao;

import db.Database;
import model.Option;

import java.sql.SQLException;
import java.util.List;

/**
 * Catálogos para las listas desplegables.
 */
public class CatalogDao {

    private static final String JOBS_SQL = """
            SELECT job_id, job_id || ' - ' || job_title
              FROM HR.JOBS
             ORDER BY job_id""";

    private static final String DEPARTMENTS_SQL = """
            SELECT department_id, department_id || ' - ' || department_name
              FROM HR.DEPARTMENTS
             ORDER BY department_id""";

    private static final String MANAGERS_SQL = """
            SELECT employee_id, employee_id || ' - ' || TRIM(first_name || ' ' || last_name)
              FROM HR.EMPLOYEES
             ORDER BY employee_id""";

    private static final String CITIES_SQL = """
            SELECT DISTINCT l.city
              FROM HR.LOCATIONS l
              JOIN HR.DEPARTMENTS d ON d.location_id = l.location_id
             ORDER BY l.city""";

    private final Database database;

    public CatalogDao(Database database) {
        this.database = database;
    }

    public List<Option<String>> jobs() throws SQLException {
        return QueryRows.query(database, JOBS_SQL, List.of(),
                rs -> new Option<>(rs.getString(1), rs.getString(2)));
    }

    public List<Option<Integer>> departments() throws SQLException {
        return QueryRows.query(database, DEPARTMENTS_SQL, List.of(),
                rs -> new Option<>(rs.getInt(1), rs.getString(2)));
    }

    public List<Option<Integer>> managers() throws SQLException {
        return QueryRows.query(database, MANAGERS_SQL, List.of(),
                rs -> new Option<>(rs.getInt(1), rs.getString(2)));
    }

    public List<Option<String>> cities() throws SQLException {
        return QueryRows.query(database, CITIES_SQL, List.of(),
                rs -> new Option<>(rs.getString(1), rs.getString(1)));
    }
}
