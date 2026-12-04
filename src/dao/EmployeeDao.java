package dao;

import db.Database;
import model.NewEmployee;
import model.ValidationException;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.List;

/**
 * Consultas de los escenarios 1 y 3 y alta de empleados (Escenario 2).
 */
public class EmployeeDao {

    // Escenario 1
    public static final String EMPLOYEES_CITY_SQL = """
            SELECT e.first_name || ' ' || e.last_name AS EMPLEADO,
                   d.department_name AS DEPARTAMENTO,
                   NVL(l.city, 'Sin ciudad asignada') AS CIUDAD
              FROM HR.EMPLOYEES e
              LEFT JOIN HR.DEPARTMENTS d ON e.department_id = d.department_id
              LEFT JOIN HR.LOCATIONS l ON d.location_id = l.location_id""";

    // Escenario 3
    public static final String EMPLOYEES_MANAGER_SQL = """
            SELECT e.employee_id AS ID_EMPLEADO,
                   e.first_name || ' ' || e.last_name AS EMPLEADO,
                   e.job_id AS PUESTO,
                   e.manager_id AS ID_JEFE,
                   NVL(m.first_name || ' ' || m.last_name, 'Sin jefe asignado') AS JEFE
              FROM HR.EMPLOYEES e
              LEFT JOIN HR.EMPLOYEES m ON m.employee_id = e.manager_id
             ORDER BY e.employee_id""";

    public static final String LIST_SQL = """
            SELECT employee_id, first_name, last_name, email, phone_number, hire_date,
                   job_id, salary, commission_pct, manager_id, department_id
              FROM HR.EMPLOYEES
             ORDER BY employee_id DESC""";

    public static final String EMAIL_COUNT_SQL = """
            SELECT COUNT(*)
              FROM HR.EMPLOYEES
             WHERE UPPER(email) = UPPER(?)""";

    public static final String NEXT_ID_SQL = "SELECT HR.EMPLOYEES_SEQ.NEXTVAL FROM dual";
//----Escenario 2 ------
    public static final String INSERT_SQL = """ 
            INSERT INTO HR.EMPLOYEES (
                employee_id, first_name, last_name, email, phone_number, hire_date,
                job_id, salary, commission_pct, manager_id, department_id
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)""";

    private final Database database;

    public EmployeeDao(Database database) {
        this.database = database;
    }

    public List<Object[]> employeesWithCity() throws SQLException {
        return QueryRows.table(database, EMPLOYEES_CITY_SQL, List.of());
    }

    public List<Object[]> employeesWithManager() throws SQLException {
        return QueryRows.table(database, EMPLOYEES_MANAGER_SQL, List.of());
    }

    public List<Object[]> allEmployees() throws SQLException {
        return QueryRows.table(database, LIST_SQL, List.of());
    }

    /**
     * Inserta un empleado en una transacción y devuelve el ID generado por la secuencia.
     */
    public int insert(NewEmployee employee) throws SQLException, ValidationException {
        try (Connection connection = database.getConnection()) {
            connection.setAutoCommit(false);
            try {
                if (emailExists(connection, employee.email())) {
                    throw new ValidationException("Email " + employee.email() + " is already registered.");
                }
                int id = nextId(connection);
                try (PreparedStatement statement = connection.prepareStatement(INSERT_SQL)) {
                    statement.setInt(1, id);
                    statement.setString(2, employee.firstName());
                    statement.setString(3, employee.lastName());
                    statement.setString(4, employee.email());
                    statement.setString(5, employee.phoneNumber());
                    statement.setDate(6, Date.valueOf(employee.hireDate()));
                    statement.setString(7, employee.jobId());
                    statement.setBigDecimal(8, employee.salary());
                    statement.setBigDecimal(9, employee.commissionPct());
                    statement.setObject(10, employee.managerId(), Types.NUMERIC);
                    statement.setObject(11, employee.departmentId(), Types.NUMERIC);
                    statement.executeUpdate();
                }
                connection.commit();
                return id;
            } catch (SQLException | ValidationException | RuntimeException e) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackError) {
                    e.addSuppressed(rollbackError);
                }
                throw e;
            }
        }
    }

    private boolean emailExists(Connection connection, String email) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(EMAIL_COUNT_SQL)) {
            statement.setString(1, email);
            try (ResultSet rs = statement.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    private int nextId(Connection connection) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(NEXT_ID_SQL);
             ResultSet rs = statement.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }
}
