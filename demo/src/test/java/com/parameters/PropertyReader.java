package com.parameters;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.Properties;

public final class PropertyReader {
    private final Properties values = new Properties();

    public PropertyReader(String resource) {
        try (InputStream stream = PropertyReader.class.getClassLoader().getResourceAsStream(resource)) {
            if (stream == null) {
                throw new IllegalArgumentException("Missing classpath configuration: " + resource);
            }
            values.load(stream);
        } catch (IOException exception) {
            throw new UncheckedIOException("Cannot read configuration " + resource, exception);
        }
    }

    public String get(String key) {
        String value = System.getProperty(key, values.getProperty(key));
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Missing required configuration: " + key);
        }
        return value.trim();
    }

    public int positiveInt(String key) {
        int value = Integer.parseInt(get(key));
        if (value < 1) {
            throw new IllegalArgumentException(key + " must be positive");
        }
        return value;
    }
}
