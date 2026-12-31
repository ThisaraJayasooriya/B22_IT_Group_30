package com.itqa.config;

import java.io.IOException;
import java.util.Properties;

public final class Config {
    private static final Properties defaults = new Properties();
    static {
        try (var stream = Config.class.getResourceAsStream("/config.properties")) {
            if (stream == null) throw new IllegalStateException("Missing config.properties");
            defaults.load(stream);
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }
    private Config() {}
    public static String get(String key) {
        return System.getProperty(key, defaults.getProperty(key));
    }
    public static String baseUrl() {
        return get("base.url").replaceAll("/+$", "");
    }
    public static int timeoutMs() {
        return Integer.parseInt(get("timeout.seconds")) * 1000;
    }
}
