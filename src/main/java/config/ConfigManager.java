package config;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Properties;

public class ConfigManager {

    private static Properties properties;
    private static volatile boolean dirty;
    private static final String FILE_PATH = "src/test/resources/config.properties";

    static {
        loadProperties();
    }

    private static void loadProperties() {
        try (FileInputStream input = new FileInputStream(FILE_PATH)) {
            properties = new Properties();
            properties.load(input);
        } catch (IOException e) {
            throw new RuntimeException("Failed to load config.properties file at " + FILE_PATH);
        }
    }

    // Central Logic: Prepends 'qa.' or 'sandbox.' to the key
    private static String getEnvProperty(String key) {
        String env = properties.getProperty("target.env");
        if (env == null) env = "qa"; // Default fallback

        String envKey = env + "." + key;
        String value = properties.getProperty(envKey);

        // If an env-specific value isn't found, try the global key (like auth.endpoint)
        return (value != null) ? value : properties.getProperty(key);
    }

    public static String getProperty(String key) {
        String value = properties.getProperty(key);
        if (value == null) {
            throw new RuntimeException("Property '" + key + "' not found in config.properties!");
        }
        return value;
    }

    // --- Convenience Methods ---
    public static String getBaseUrl() {
        return getEnvProperty("base.url");
    }

    /** Base URL for UPI / app APIs (e.g. VPA create, response fetch). Issuance APIs use {@link #getBaseUrl()}. */
    public static String getAppBaseUrl() {
        return getEnvProperty("app.base.url");
    }

    /** Fixed JWT for all VPA-related requests (vpa create, response fetch). */
    public static String getVpaJwtToken() {
        return getProperty("vpa.jwt.token");
    }

    public static String getAuthEndpoint() {
        return getProperty("auth.endpoint");
    }

    public static String getAuthEmail() {
        return getEnvProperty("auth.email");
    }

    public static String getAuthPassword() {
        return getEnvProperty("auth.password");
    }

    // Updates in-memory only; call flushToFile() to persist (e.g. from suite listener).
    public static void setProperty(String key, String value) {
        properties.setProperty(key, value);
        dirty = true;
    }

    /** Writes in-memory properties to config file. Call from suite listener for batched I/O. */
    public static void flushToFile() {
        if (!dirty || properties == null) return;
        try (FileOutputStream output = new FileOutputStream(FILE_PATH)) {
            properties.store(output, "Dynamically updated by automation framework");
            dirty = false;
        } catch (IOException e) {
            System.err.println("Failed to write to config.properties!");
        }
    }
}