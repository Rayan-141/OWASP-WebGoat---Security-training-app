package edu.stqa.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/** Loads defaults from config.properties; environment variables can override them. */
public final class Config {
    private static final Properties VALUES = new Properties();
    static {
        try (InputStream input = Config.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (input != null) VALUES.load(input);
        } catch (IOException exception) {
            throw new ExceptionInInitializerError(exception);
        }
    }
    private Config() { }
    public static String baseUrl() {
        return System.getenv().getOrDefault("WEBGOAT_BASE_URL", VALUES.getProperty("baseUrl", "http://127.0.0.1:8090"));
    }
    public static boolean headless() {
        return Boolean.parseBoolean(System.getenv().getOrDefault("STQA_HEADLESS", VALUES.getProperty("headless", "true")));
    }
    public static int timeoutSeconds() {
        return Integer.parseInt(VALUES.getProperty("timeoutSeconds", "10"));
    }
}
