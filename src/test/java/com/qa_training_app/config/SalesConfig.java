package com.qa_training_app.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * The accounts used by the M3 sales tests. A value is looked for in this order:
 * 1. the command line, for example -Dadmin.password=...
 * 2. local.properties, which holds the passwords and is not in Git
 * 3. sales.properties, which holds the usernames
 */
public final class SalesConfig {

    private static final Path LOCAL_FILE = Path.of("local.properties");
    private static final Properties SETTINGS = readFiles();

    private SalesConfig() {
    }

    public static String adminUsername() {
        return get("admin.username");
    }

    public static String adminPassword() {
        return get("admin.password");
    }

    public static String clientUsername() {
        return get("client.username");
    }

    public static String clientPassword() {
        return get("client.password");
    }

    private static String get(String name) {
        String value = System.getProperty(name, SETTINGS.getProperty(name));
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("The setting \"" + name + "\" is missing. "
                    + "Copy local.properties.example to local.properties and fill it in (see README.md).");
        }
        return value.trim();
    }

    private static Properties readFiles() {
        Properties settings = new Properties();
        try (InputStream usernames = SalesConfig.class.getResourceAsStream("/sales.properties")) {
            settings.load(usernames);
            if (Files.exists(LOCAL_FILE)) {
                try (InputStream passwords = Files.newInputStream(LOCAL_FILE)) {
                    settings.load(passwords);
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("The settings files could not be read", e);
        }
        return settings;
    }
}
