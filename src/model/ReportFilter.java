package model;

import java.math.BigDecimal;

/** Filtros opcionales del reporte dinámico de empleados (Escenario 4). */
public record ReportFilter(Integer departmentId, String city, BigDecimal minSalary, BigDecimal maxSalary) {
}
