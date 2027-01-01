package com.itqa.config;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

public final class Config {
    private static final Properties defaults = new Properties();
    private static final Map<String, String> dotenv = new HashMap<>();

    static {
        try (var stream = Config.class.getResourceAsStream("/config.properties")) {
            if (stream == null) throw new IllegalStateException("Missing config.properties");
            defaults.load(stream);
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
        loadDotEnv(Path.of(".env"));
    }

    private Config() {}

    private static void loadDotEnv(Path path) {
        if (!Files.isRegularFile(path)) return;
        try {
            for (String rawLine : Files.readAllLines(path)) {
                String line = rawLine.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;
                int eq = line.indexOf('=');
                if (eq <= 0) continue;
                String key = line.substring(0, eq).trim();
                String value = line.substring(eq + 1).trim();
                if ((value.startsWith("\"") && value.endsWith("\""))
                        || (value.startsWith("'") && value.endsWith("'"))) {
                    value = value.substring(1, value.length() - 1);
                }
                dotenv.put(key, value);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Failed to read .env file", e);
        }
    }

    public static String get(String key) {
        return System.getProperty(key, defaults.getProperty(key));
    }

    public static String baseUrl() {
        return get("base.url").replaceAll("/+$", "");
    }

    public static int timeoutMs() {
        return Integer.parseInt(get("timeout.seconds")) * 1000;
    }

    public static double slowMoMs() {
        String value = get("slow.mo");
        return (value == null || value.isBlank()) ? 0 : Double.parseDouble(value);
    }

    public static String adminUsername() {
        return requiredSecret("admin.username", "ADMIN_USERNAME");
    }

    public static String adminPassword() {
        return requiredSecret("admin.password", "ADMIN_PASSWORD");
    }

    public static String adminFullName() {
        return requiredSecret("admin.full.name", "ADMIN_FULL_NAME");
    }

    public static String adminEmail() {
        return requiredSecret("admin.email", "ADMIN_EMAIL");
    }

    public static String clientUsername() {
        return requiredSecret("client.username", "CLIENT_USERNAME");
    }

    public static String clientPassword() {
        return requiredSecret("client.password", "CLIENT_PASSWORD");
    }

    public static String clientFullName() {
        return requiredSecret("client.full.name", "CLIENT_FULL_NAME");
    }

    public static String clientEmail() {
        return requiredSecret("client.email", "CLIENT_EMAIL");
    }

    private static String requiredSecret(String propertyKey, String envKey) {
        String value = System.getProperty(propertyKey);
        if (value == null || value.isBlank()) {
            value = dotenv.get(envKey);
        }
        if (value == null || value.isBlank()) {
            value = System.getenv(envKey);
        }
        if (value == null || value.isBlank()) {
            throw new IllegalStateException(
                    "Missing credential: set " + envKey + " in .env / environment or -D" + propertyKey + "=...");
        }
        return value;
    }
}
