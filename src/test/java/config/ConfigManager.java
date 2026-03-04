package config;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Paths;
import java.util.Properties;

public class ConfigManager {

    private static Properties properties;
    private static volatile boolean dirty;
    /** Path for reading: use classpath or user.dir so it works in Maven fork. Write path = user.dir so changes persist. */
    private static final String FILE_PATH = resolveWritePath();

    private static String resolveWritePath() {
        String base = System.getProperty("user.dir");
        return Paths.get(base, "src/test/resources/config.properties").toAbsolutePath().toString();
    }

    static {
        loadProperties();
    }

    private static void loadProperties() {
        properties = new Properties();
        // 1) Try user.dir path (IDE / local Maven)
        String userDirPath = resolveWritePath();
        File userDirFile = new File(userDirPath);
        if (userDirFile.exists()) {
            try (FileInputStream input = new FileInputStream(userDirPath)) {
                properties.load(input);
                return;
            } catch (IOException e) {
                throw new RuntimeException("Failed to load config from " + userDirPath, e);
            }
        }
        // 2) Try classpath (works in Maven forked JVM when user.dir may differ)
        try (InputStream stream = ConfigManager.class.getResourceAsStream("/config.properties")) {
            if (stream != null) {
                properties.load(stream);
                return;
            }
        } catch (IOException e) {
            // fall through
        }
        throw new RuntimeException("config.properties not found at " + userDirPath + " and not on classpath. Run from project root.");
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
    /** Base URL for UPI / app APIs (e.g. VPA create, response fetch). Issuance APIs use {@link #getBaseUrl()}. */
    public static String getAppBaseUrl() { return getEnvProperty("app.base.url"); }
    /** Fixed JWT for all VPA-related requests (vpa create, response fetch). */
    public static String getVpaJwtToken() { return getProperty("vpa.jwt.token"); }
    public static String getAuthEmail() { return getEnvProperty("auth.email"); }
    public static String getAuthPassword() { return getEnvProperty("auth.password"); }
    public static String getAuthEndpoint() { return getProperty("auth.endpoint"); }

    /** Updates in-memory only for speed; call {@link #flushToFile()} (e.g. in suite listener) to persist. */
    public static void setProperty(String key, String value) {
        properties.setProperty(key, value);
        dirty = true;
    }

    /** Writes in-memory properties to config file once. Call from suite listener for batched I/O. */
    public static void flushToFile() {
        if (!dirty || properties == null) return;
        try (FileOutputStream output = new FileOutputStream(FILE_PATH)) {
            properties.store(output, "Dynamically updated by automation framework");
            dirty = false;
        } catch (IOException e) {
            System.err.println("ConfigManager: Failed to write config to " + FILE_PATH + " - " + e.getMessage());
            e.printStackTrace();
        }
    }
}