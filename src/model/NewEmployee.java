package model;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Datos ya validados de un alta en HR.EMPLOYEES. Los campos opcionales pueden ser null.
 */
public record NewEmployee(
        String firstName,
        String lastName,
        String email,
        String phoneNumber,
        LocalDate hireDate,
        String jobId,
        BigDecimal salary,
        BigDecimal commissionPct,
        Integer managerId,
        Integer departmentId) {
}
