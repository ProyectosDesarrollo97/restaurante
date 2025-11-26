package supermarket.config;

import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class DatabaseConfig {
    private static final String PROPERTIES_FILE = "db.properties";
    private static final String KEY_URL = "db.url";
    private static final String KEY_USER = "db.user";
    private static final String KEY_PASSWORD = "db.password";

    private DatabaseConfig() {
    }

    public static Connection getConnection() throws SQLException {
        Properties props = loadProperties();

        String url = firstNonBlank(
                props.getProperty(KEY_URL),
                System.getenv("DB_URL")
        );
        String user = firstNonBlank(
                props.getProperty(KEY_USER),
                System.getenv("DB_USER")
        );
        String password = firstNonBlank(
                props.getProperty(KEY_PASSWORD),
                System.getenv("DB_PASSWORD")
        );

        if (isBlank(url) || isBlank(user) || isBlank(password)) {
            throw new IllegalStateException("Configura db.url, db.user y db.password en " + PROPERTIES_FILE + " o variables de entorno DB_URL/DB_USER/DB_PASSWORD");
        }

        try {
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
        } catch (ClassNotFoundException ignored) {
            
        }

        return DriverManager.getConnection(url, user, password);
    }

    private static Properties loadProperties() {
        Properties props = new Properties();
        Path path = Path.of(PROPERTIES_FILE);
        if (Files.exists(path)) {
            try (FileInputStream fis = new FileInputStream(path.toFile())) {
                props.load(fis);
            } catch (IOException e) {
                throw new IllegalStateException("No se pudo leer " + PROPERTIES_FILE, e);
            }
        }
        return props;
    }

    private static String firstNonBlank(String... values) {
        for (String value : values) {
            if (!isBlank(value)) {
                return value;
            }
        }
        return null;
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
