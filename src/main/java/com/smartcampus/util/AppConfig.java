package com.smartcampus.util;

import com.smartcampus.exception.AppException;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

/**
 * Loads application configuration from environment variables, an external config file,
 * or classpath db.properties without hardcoding sensitive credentials in source code.
 */
public final class AppConfig {

    private static final Properties PROPERTIES = new Properties();

    static {
        loadProperties();
    }

    private AppConfig() {
    }

    private static synchronized void loadProperties() {
        // 1. Try classpath db.properties (optional local dev file)
        try (InputStream is = AppConfig.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (is != null) {
                PROPERTIES.load(is);
            }
        } catch (IOException ignored) {
            // Fall through to external file / environment variables
        }

        // 2. Override with external config file if SMART_CAMPUS_CONFIG is set
        String externalPath = System.getProperty("smartcampus.config");
        if (externalPath == null || externalPath.isBlank()) {
            externalPath = System.getenv("SMART_CAMPUS_CONFIG");
        }
        if (externalPath != null && !externalPath.isBlank()) {
            Path path = Paths.get(externalPath);
            if (Files.exists(path)) {
                try (InputStream fis = new FileInputStream(path.toFile())) {
                    PROPERTIES.load(fis);
                } catch (IOException e) {
                    throw new AppException("Failed to read external configuration file: " + externalPath, e);
                }
            }
        }
    }

    private static String resolve(String envKey, String propKey, String defaultValue) {
        String envVal = System.getenv(envKey);
        if (envVal != null && !envVal.isBlank()) {
            return envVal.trim();
        }
        String sysVal = System.getProperty(propKey);
        if (sysVal != null && !sysVal.isBlank()) {
            return sysVal.trim();
        }
        String propVal = PROPERTIES.getProperty(propKey);
        if (propVal != null && !propVal.isBlank()) {
            return propVal.trim();
        }
        return defaultValue;
    }

    public static String getDbUrl() {
        return resolve(
                "SMART_CAMPUS_DB_URL",
                "db.url",
                "jdbc:mysql://localhost:3306/smart_campus_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Kolkata&characterEncoding=UTF-8"
        );
    }

    public static String getDbUsername() {
        return resolve("SMART_CAMPUS_DB_USER", "db.username", "root");
    }

    public static String getDbPassword() {
        String password = resolve("SMART_CAMPUS_DB_PASSWORD", "db.password", null);
        if (password == null || "CHANGE_ME_LOCAL_MYSQL_PASSWORD".equals(password)) {
            throw new AppException(
                    "Database password is not configured. Set SMART_CAMPUS_DB_PASSWORD environment variable "
                            + "or create src/main/resources/db.properties from db.properties.example."
            );
        }
        return password;
    }

    public static Path getUploadDirectory() {
        String defaultDir = Paths.get(System.getProperty("user.home"), "smart-campus-uploads").toString();
        String configured = resolve("SMART_CAMPUS_UPLOAD_DIR", "upload.dir", defaultDir);
        return Paths.get(configured).toAbsolutePath().normalize();
    }

    public static int getMatchingThreshold() {
        String raw = resolve("SMART_CAMPUS_MATCH_THRESHOLD", "matching.threshold",
                String.valueOf(Constants.DEFAULT_MATCH_THRESHOLD));
        try {
            int val = Integer.parseInt(raw);
            return Math.max(0, Math.min(100, val));
        } catch (NumberFormatException e) {
            return Constants.DEFAULT_MATCH_THRESHOLD;
        }
    }
}
