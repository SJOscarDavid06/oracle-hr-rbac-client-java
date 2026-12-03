package db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Locale;
import java.util.Properties;
import java.util.Set;

/**
 * Fábrica de conexiones JDBC. Cada operación abre su propia conexión y la cierra
 * con try-with-resources. Rechaza las cuentas administrativas y la del propietario de HR.
 */
public final class Database {

    private static final Set<String> FORBIDDEN_USERS = Set.of("SYS", "SYSTEM", "HR");
    public static final String SESSION_USER_SQL = "SELECT USER FROM dual";

    private final String url;
    private final String user;
    private final String password;
    private String sessionUser;

    private Database(String url, String user, String password) {
        this.url = url;
        this.user = user;
        this.password = password;
    }

    /**
     * Valida el usuario, abre una conexión de prueba y confirma la identidad de la sesión.
     */
    public static Database connect(String url, String user, String password) throws SQLException {
        rejectForbiddenUser(user);
        Database database = new Database(url, user.trim(), password);
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(SESSION_USER_SQL);
             ResultSet rs = statement.executeQuery()) {
            rs.next();
            database.sessionUser = rs.getString(1);
        }
        // Segunda comprobación con el usuario que realmente informa el servidor
        rejectForbiddenUser(database.sessionUser);
        return database;
    }

    static void rejectForbiddenUser(String user) throws SQLException {
        // Solo nombres simples: así no se admiten formas como "sys as sysdba" o usuarios proxy
        String name = user == null ? "" : user.trim();
        if (!name.matches("[A-Za-z][A-Za-z0-9_$#]*")) {
            throw new SQLException("Enter a plain database user name.");
        }
        if (FORBIDDEN_USERS.contains(name.toUpperCase(Locale.ROOT))) {
            throw new SQLException("Connecting as " + name.toUpperCase(Locale.ROOT)
                    + " is not allowed. Use the dedicated application user.");
        }
    }

    public Connection getConnection() throws SQLException {
        Properties properties = new Properties();
        properties.setProperty("user", user);
        properties.setProperty("password", password);
        properties.setProperty("oracle.net.CONNECT_TIMEOUT", "10000");
        return DriverManager.getConnection(url, properties);
    }

    public String getUrl() {
        return url;
    }

    /** Usuario devuelto por SELECT USER FROM dual. */
    public String getSessionUser() {
        return sessionUser;
    }
}
