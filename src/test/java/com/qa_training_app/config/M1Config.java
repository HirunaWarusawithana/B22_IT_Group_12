package com.qa_training_app.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.Properties;

/** Settings used only by the M1 tests (m1.properties). A -D option wins over the file. */
public final class M1Config {

    private M1Config() {
    }

    public static String get(String key) {
        try (InputStream file = M1Config.class.getResourceAsStream("/m1.properties")) {
            Properties properties = new Properties();
            properties.load(file);
            return System.getProperty(key, properties.getProperty(key));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
