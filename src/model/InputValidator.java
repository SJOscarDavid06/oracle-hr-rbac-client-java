package model;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Locale;

/**
 * Validaciones de formularios y filtros. Los límites corresponden a las columnas de HR.EMPLOYEES.
 */
public final class InputValidator {

    private static final BigDecimal MAX_SALARY = new BigDecimal("999999.99");      // NUMBER(8,2)
    private static final BigDecimal MAX_COMMISSION = new BigDecimal("0.99");       // NUMBER(2,2)

    private InputValidator() {
    }

    public static NewEmployee newEmployee(String firstName, String lastName, String email,
                                          String phoneNumber, String hireDate, String jobId,
                                          String salary, String commissionPct,
                                          Integer managerId, Integer departmentId)
            throws ValidationException {
        String first = text("First name", firstName, 20, false);
        String last = text("Last name", lastName, 25, true);
        // HR guarda los correos en mayúsculas; así la restricción de unicidad no depende de la caja
        String mail = text("Email", email, 25, true).toUpperCase(Locale.ROOT);
        if (mail.chars().anyMatch(Character::isWhitespace)) {
            throw new ValidationException("Email cannot contain spaces.");
        }
        String phone = text("Phone number", phoneNumber, 20, false);
        LocalDate date = date(hireDate);
        if (jobId == null) {
            throw new ValidationException("Job is required.");
        }

        BigDecimal pay = decimal("Salary", salary);
        if (pay != null) {
            if (pay.signum() <= 0) {
                throw new ValidationException("Salary must be greater than 0.");
            }
            checkRange("Salary", pay, MAX_SALARY);
        }

        BigDecimal commission = decimal("Commission %", commissionPct);
        if (commission != null) {
            if (commission.signum() < 0) {
                throw new ValidationException("Commission % cannot be negative.");
            }
            checkRange("Commission %", commission, MAX_COMMISSION);
        }

        return new NewEmployee(first, last, mail, phone, date, jobId, pay, commission,
                managerId, departmentId);
    }

    public static ReportFilter reportFilter(Integer departmentId, String city,
                                            String minSalary, String maxSalary)
            throws ValidationException {
        BigDecimal min = nonNegative("Minimum salary", minSalary);
        BigDecimal max = nonNegative("Maximum salary", maxSalary);
        if (min != null && max != null && min.compareTo(max) > 0) {
            throw new ValidationException("Minimum salary cannot be greater than maximum salary.");
        }
        return new ReportFilter(departmentId, city, min, max);
    }

    public static ManagerFilter managerFilter(String minEmployees, String minAverageSalary)
            throws ValidationException {
        BigDecimal count = nonNegative("Minimum employees", minEmployees);
        Integer employees = null;
        if (count != null) {
            try {
                employees = count.intValueExact();
            } catch (ArithmeticException e) {
                throw new ValidationException("Minimum employees must be a whole number.");
            }
        }
        return new ManagerFilter(employees, nonNegative("Minimum average salary", minAverageSalary));
    }

    /** Devuelve el texto recortado, o null si está vacío y es opcional. */
    private static String text(String field, String value, int maxBytes, boolean required)
            throws ValidationException {
        String trimmed = value == null ? "" : value.trim();
        if (trimmed.isEmpty()) {
            if (required) {
                throw new ValidationException(field + " is required.");
            }
            return null;
        }
        // Las columnas VARCHAR2 de HR se miden en bytes: una tilde ocupa dos en UTF-8
        if (trimmed.getBytes(StandardCharsets.UTF_8).length > maxBytes) {
            throw new ValidationException(field + " is too long (maximum " + maxBytes
                    + " characters; accented letters count double).");
        }
        return trimmed;
    }

    private static LocalDate date(String value) throws ValidationException {
        String trimmed = value == null ? "" : value.trim();
        if (trimmed.isEmpty()) {
            throw new ValidationException("Hire date is required.");
        }
        if (!trimmed.matches("\\d{4}-\\d{2}-\\d{2}")) {
            throw new ValidationException("Hire date must use the format YYYY-MM-DD.");
        }
        try {
            return LocalDate.parse(trimmed);
        } catch (DateTimeParseException e) {
            throw new ValidationException("Hire date is not a valid calendar date.");
        }
    }

    /** Convierte un número con punto decimal; vacío equivale a null. */
    private static BigDecimal decimal(String field, String value) throws ValidationException {
        String trimmed = value == null ? "" : value.trim();
        if (trimmed.isEmpty()) {
            return null;
        }
        // Se excluye la notación científica y la coma, que daría valores ambiguos
        if (!trimmed.matches("-?(\\d{1,12}(\\.\\d{0,6})?|\\.\\d{1,6})")) {
            throw new ValidationException(field + " must be a number (use a dot for decimals).");
        }
        return new BigDecimal(trimmed);
    }

    private static BigDecimal nonNegative(String field, String value) throws ValidationException {
        BigDecimal number = decimal(field, value);
        if (number != null && number.signum() < 0) {
            throw new ValidationException(field + " cannot be negative.");
        }
        return number;
    }

    private static void checkRange(String field, BigDecimal value, BigDecimal max)
            throws ValidationException {
        if (value.stripTrailingZeros().scale() > 2) {
            throw new ValidationException(field + " allows at most 2 decimal places.");
        }
        if (value.compareTo(max) > 0) {
            throw new ValidationException(field + " cannot exceed " + max.toPlainString() + ".");
        }
    }
}
