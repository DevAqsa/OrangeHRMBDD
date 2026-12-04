package com.orangehrm.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/** Reads config.properties; JVM system properties take precedence over file values. */
public final class ConfigReader {

    private static final Properties PROPS = load();

    private ConfigReader() {
    }

    /** Loads config.properties, then config-{env}.properties on top when -Denv is set. */
    private static Properties load() {
        Properties props = new Properties();
        loadInto(props, "config.properties");
        String env = System.getProperty("env");
        if (env != null && !env.isBlank()) {
            loadInto(props, "config-" + env.trim() + ".properties");
        }
        return props;
    }

    private static void loadInto(Properties props, String resource) {
        try (InputStream in = ConfigReader.class.getClassLoader().getResourceAsStream(resource)) {
            if (in == null) {
                throw new IllegalStateException(resource + " not found on the test classpath");
            }
            props.load(in);
        } catch (IOException e) {
            throw new IllegalStateException("Could not read " + resource, e);
        }
    }

    public static String get(String key) {
        String value = System.getProperty(key);
        if (value == null || value.isBlank()) {
            value = PROPS.getProperty(key);
        }
        if (value == null) {
            throw new IllegalArgumentException("Missing configuration key: " + key);
        }
        return value.trim();
    }

    public static int getInt(String key) {
        return Integer.parseInt(get(key));
    }

    public static boolean getBoolean(String key) {
        return Boolean.parseBoolean(get(key));
    }
}
