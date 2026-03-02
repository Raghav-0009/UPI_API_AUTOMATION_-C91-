package config;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Properties;

public class ConfigManager {

    private static Properties properties;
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

    public static String getAuthEndpoint() {
        return getProperty("auth.endpoint");
    }

    public static String getAuthEmail() {
        return getEnvProperty("auth.email");
    }

    public static String getAuthPassword() {
        return getEnvProperty("auth.password");
    }

    // Method to save Dynamic IDs (OrgId, ProgramId) back to the file
    public static void setProperty(String key, String value) {
        try (FileOutputStream output = new FileOutputStream(FILE_PATH)) {
            properties.setProperty(key, value);
            properties.store(output, "Dynamically updated by automation framework");
            System.out.println("💾 SAVED TO CONFIG: " + key + " = " + value);
        } catch (IOException e) {
            System.err.println("Failed to write to config.properties!");
        }
    }
}