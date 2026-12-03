package db;

import java.sql.SQLException;

/**
 * Traduce los errores de Oracle a mensajes comprensibles, conservando el código ORA.
 */
public final class SqlErrors {

    private SqlErrors() {
    }

    public static String describe(Throwable error) {
        if (!(error instanceof SQLException sql)) {
            return "Unexpected error: " + error.getMessage();
        }
        String detail = sql.getMessage() == null ? "" : sql.getMessage().split("\\R")[0];
        String friendly = switch (sql.getErrorCode()) {
            case 1 -> "A record with the same unique value already exists (check the email).";
            case 942 -> "Table or view not accessible. Run sql/01_create_user_and_grants.sql.";
            case 1017 -> "Invalid user name or password.";
            case 1031 -> "Insufficient privileges. Check the GRANTs of the application user.";
            case 1045 -> "The user lacks the CREATE SESSION privilege.";
            case 1400 -> "A required field is empty.";
            case 1438, 12899 -> "A value is too large for its column.";
            case 2289 -> "Sequence not accessible. Grant SELECT on HR.EMPLOYEES_SEQ.";
            case 2290 -> "A value violates a table check constraint.";
            case 2291 -> "The selected job, department or manager no longer exists.";
            case 12505, 12514 -> "The listener does not know that service. Check the connection string.";
            case 12541, 17002 -> "Cannot reach the database. Check that Oracle and its listener are running.";
            case 20205 -> "HR only allows changes during office hours (trigger SECURE_EMPLOYEES).";
            case 28000 -> "The account is locked.";
            case 28001 -> "The password has expired.";
            default -> null;
        };
        // Los errores propios de la aplicación (código 0) ya traen un mensaje legible
        if (friendly == null) {
            return detail;
        }
        return friendly + " [ORA-" + String.format("%05d", sql.getErrorCode()) + "]";
    }
}
