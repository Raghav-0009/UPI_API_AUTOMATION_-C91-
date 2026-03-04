package config;

import org.testng.ISuite;
import org.testng.ISuiteListener;

/**
 * Flushes ConfigManager to disk once at the end of the suite to reduce I/O during test run.
 */
public class ConfigFlushListener implements ISuiteListener {

    @Override
    public void onFinish(ISuite suite) {
        ConfigManager.flushToFile();
    }
}
