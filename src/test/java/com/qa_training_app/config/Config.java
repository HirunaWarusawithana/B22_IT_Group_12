package com.qa_training_app.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.Properties;

/** Provides access to the settings in {@code config.properties}. */
public final class Config {

    private static final Properties FILE = load();

    private Config() {
    }

    public static String baseUrl() {
        return get("base.url");
    }

    public static String clientUsername() { return get("client.username");}

    public static String clientPassword() { return get("client.password");}

    public static boolean headless() {
        return Boolean.parseBoolean(get("headless"));
    }

    public static int timeoutSeconds() {
        return Integer.parseInt(get("timeout.seconds"));
    }
        public static String adminUsername() {
        return get("admin.username");
    }

    public static String adminPassword() {
        return get("admin.password");
    }

    /** A value typed in the command line, such as -Dheadless=true, wins over the file. */
    private static String get(String key) {
        String value = System.getProperty(key, FILE.getProperty(key));
        if (value == null) {
            throw new IllegalStateException("Missing in config.properties: " + key);
        }
        return value.trim();
    }

    private static Properties load() {
        try (InputStream file = Config.class.getResourceAsStream("/config.properties")) {
            if (file == null) {
                throw new IllegalStateException("config.properties was not found in src/test/resources");
            }
            Properties properties = new Properties();
            properties.load(file);
            return properties;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public static String requiredEnvironmentVariable(String name) {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Set the " + name + " environment variable before running this test.");
        }
        return value;
    }
}
