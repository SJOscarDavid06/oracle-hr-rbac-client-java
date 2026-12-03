package model;

import java.math.BigDecimal;

/** Filtros opcionales del reporte de managers (Escenario 5). */
public record ManagerFilter(Integer minEmployees, BigDecimal minAverageSalary) {
}
