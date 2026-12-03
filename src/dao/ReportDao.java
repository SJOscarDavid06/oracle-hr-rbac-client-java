package dao;

import db.Database;
import model.ManagerFilter;
import model.ReportFilter;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Reportes con filtros opcionales (escenarios 4 y 5). Solo se concatenan fragmentos
 * fijos de SQL; los valores del usuario viajan siempre como parámetros.
 */
public class ReportDao {

    /** SQL final y valores de sus marcadores, en orden. */
    public record Query(String sql, List<Object> parameters) {
    }

    private final Database database;

    public ReportDao(Database database) {
        this.database = database;
    }

    public static Query employeeReportQuery(ReportFilter filter) {
        StringBuilder sql = new StringBuilder("""
                SELECT TRIM(e.first_name || ' ' || e.last_name) AS employee,
                       d.department_name,
                       l.city,
                       TRIM(m.first_name || ' ' || m.last_name) AS manager,
                       e.salary,
                       GREATEST(TRUNC(MONTHS_BETWEEN(TRUNC(SYSDATE), e.hire_date)), 0) AS seniority_months
                  FROM HR.EMPLOYEES e
                  LEFT JOIN HR.DEPARTMENTS d ON d.department_id = e.department_id
                  LEFT JOIN HR.LOCATIONS l ON l.location_id = d.location_id
                  LEFT JOIN HR.EMPLOYEES m ON m.employee_id = e.manager_id
                 WHERE 1 = 1""");
        List<Object> parameters = new ArrayList<>();
        addCondition(sql, parameters, "\n   AND e.department_id = ?", filter.departmentId());
        addCondition(sql, parameters, "\n   AND l.city = ?", filter.city());
        addCondition(sql, parameters, "\n   AND e.salary >= ?", filter.minSalary());
        addCondition(sql, parameters, "\n   AND e.salary <= ?", filter.maxSalary());
        sql.append("\n ORDER BY e.last_name, e.first_name");
        return new Query(sql.toString(), parameters);
    }

    public static Query managerReportQuery(ManagerFilter filter) {
        StringBuilder sql = new StringBuilder("""
                WITH team AS (
                    SELECT manager_id,
                           COUNT(*) AS team_size,
                           AVG(salary) AS average_salary,
                           MAX(salary) AS top_salary
                      FROM HR.EMPLOYEES
                     WHERE manager_id IS NOT NULL
                     GROUP BY manager_id
                    HAVING 1 = 1""");
        List<Object> parameters = new ArrayList<>();
        addCondition(sql, parameters, "\n       AND COUNT(*) >= ?", filter.minEmployees());
        addCondition(sql, parameters, "\n       AND AVG(salary) >= ?", filter.minAverageSalary());
        sql.append("""

                )
                SELECT m.employee_id,
                       TRIM(m.first_name || ' ' || m.last_name) AS manager,
                       t.team_size,
                       ROUND(t.average_salary, 2) AS average_salary,
                       LISTAGG(TRIM(e.first_name || ' ' || e.last_name), ', ')
                           WITHIN GROUP (ORDER BY e.last_name, e.first_name) AS top_paid,
                       t.top_salary
                  FROM team t
                  JOIN HR.EMPLOYEES m ON m.employee_id = t.manager_id
                  LEFT JOIN HR.EMPLOYEES e ON e.manager_id = t.manager_id AND e.salary = t.top_salary
                 GROUP BY m.employee_id, m.first_name, m.last_name,
                          t.team_size, t.average_salary, t.top_salary
                 ORDER BY t.team_size DESC, m.last_name""");
        return new Query(sql.toString(), parameters);
    }

    public List<Object[]> employeeReport(ReportFilter filter) throws SQLException {
        Query query = employeeReportQuery(filter);
        List<Object[]> rows = QueryRows.table(database, query.sql(), query.parameters());
        for (Object[] row : rows) {
            row[5] = new Seniority(((Number) row[5]).intValue());
        }
        return rows;
    }

    public List<Object[]> managerReport(ManagerFilter filter) throws SQLException {
        Query query = managerReportQuery(filter);
        return QueryRows.table(database, query.sql(), query.parameters());
    }

    private static void addCondition(StringBuilder sql, List<Object> parameters,
                                     String fragment, Object value) {
        if (value != null) {
            sql.append(fragment);
            parameters.add(value);
        }
    }
}
