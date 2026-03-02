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
            throw new RuntimeException("Failed to load config.properties! Ensure it exists at " + FILE_PATH);
        }
    }

    public static String getProperty(String key) {
        return properties.getProperty(key);
    }

    // Central Logic: Combines 'target.env' with the requested key (e.g., qa.base.url)
    private static String getEnvProperty(String key) {
        String env = getProperty("target.env");
        if (env == null) env = "qa"; // Default to QA if not set

        String value = getProperty(env + "." + key);
        if (value == null) {
            // Fallback to check if the key exists without a prefix (like auth.endpoint)
            value = getProperty(key);
        }
        return value;
    }

    public static String getBaseUrl() { return getEnvProperty("base.url"); }
    public static String getAuthEmail() { return getEnvProperty("auth.email"); }
    public static String getAuthPassword() { return getEnvProperty("auth.password"); }
    public static String getAuthEndpoint() { return getProperty("auth.endpoint"); }

    public static void setProperty(String key, String value) {
        try (FileOutputStream output = new FileOutputStream(FILE_PATH)) {
            properties.setProperty(key, value);
            properties.store(output, "Dynamically updated by automation framework");
            System.out.println("💾 SAVED TO CONFIG: " + key + " = " + value);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}