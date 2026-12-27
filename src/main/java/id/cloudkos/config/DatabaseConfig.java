package id.cloudkos.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Memuat kredensial koneksi dari variabel lingkungan atau berkas lokal. */
public record DatabaseConfig(String url, String username, String password) {
    public static DatabaseConfig load() {
        Properties fileProperties = new Properties();
        Path configPath = Path.of(System.getenv().getOrDefault(
                "CLOUD_KOS_CONFIG", "db.properties"));
        if (Files.exists(configPath)) {
            try (InputStream input = Files.newInputStream(configPath)) {
                fileProperties.load(input);
            } catch (IOException exception) {
                throw new IllegalStateException("Berkas konfigurasi Cloud Kos tidak dapat dibaca.", exception);
            }
        }
        return new DatabaseConfig(
                setting("CLOUD_KOS_DB_URL", "db.url", fileProperties),
                setting("CLOUD_KOS_DB_USERNAME", "db.username", fileProperties),
                optionalSetting("CLOUD_KOS_DB_PASSWORD", "db.password", fileProperties));
    }

    private static String setting(String environmentName, String propertyName, Properties properties) {
        String value = optionalSetting(environmentName, propertyName, properties);
        if (value.isBlank()) {
            throw new IllegalStateException(
                    "Konfigurasi " + propertyName + " belum diisi di environment atau db.properties.");
        }
        return value;
    }

    private static String optionalSetting(String environmentName, String propertyName, Properties properties) {
        String environmentValue = System.getenv(environmentName);
        String value = environmentValue != null ? environmentValue : properties.getProperty(propertyName);
        return value == null ? "" : value.trim();
    }
}
