package db;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * Parámetros de conexión leídos de db.properties (en la carpeta de trabajo).
 * La contraseña nunca se guarda en el proyecto.
 */
public record DatabaseConfig(String url, String user) {

    private static final Path CONFIG_FILE = Path.of("db.properties");
    private static final String DEFAULT_URL = "jdbc:oracle:thin:@//localhost:1521/orclpdb1";
    private static final String DEFAULT_USER = "app_client";

    public static DatabaseConfig load() {
        Properties properties = new Properties();
        if (Files.isRegularFile(CONFIG_FILE)) {
            try (Reader reader = Files.newBufferedReader(CONFIG_FILE, StandardCharsets.UTF_8)) {
                properties.load(reader);
            } catch (IOException e) {
                // Si el archivo no se puede leer se usan los valores por defecto
                System.err.println("Could not read " + CONFIG_FILE + ": " + e.getMessage());
            }
        }
        return new DatabaseConfig(
                properties.getProperty("db.url", DEFAULT_URL).trim(),
                properties.getProperty("db.user", DEFAULT_USER).trim());
    }
}
