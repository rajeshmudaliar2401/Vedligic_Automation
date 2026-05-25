package com.saucedemo.config;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * ConfigReader — singleton utility for reading config.properties.
 * All framework components obtain configuration exclusively through this class.
 */
public class ConfigReader {

    private static final Logger log = LogManager.getLogger(ConfigReader.class);
    private static final String CONFIG_FILE = "config.properties";

    private static ConfigReader instance;
    private final Properties properties;

    // -------------------------------------------------------------------------
    // Singleton initialisation
    // -------------------------------------------------------------------------

    private ConfigReader() {
        properties = new Properties();
        loadProperties();
    }

    public static synchronized ConfigReader getInstance() {
        if (instance == null) {
            instance = new ConfigReader();
        }
        return instance;
    }

    // -------------------------------------------------------------------------
    // Internal helpers
    // -------------------------------------------------------------------------

    private void loadProperties() {
        try (InputStream input = getClass().getClassLoader().getResourceAsStream(CONFIG_FILE)) {
            if (input == null) {
                throw new RuntimeException("Configuration file not found: " + CONFIG_FILE);
            }
            properties.load(input);
            log.info("Configuration loaded successfully from {}", CONFIG_FILE);
        } catch (IOException e) {
            throw new RuntimeException("Failed to load configuration: " + CONFIG_FILE, e);
        }
    }

    // -------------------------------------------------------------------------
    // Generic accessors
    // -------------------------------------------------------------------------

    public String getProperty(String key) {
        // System property overrides file value (useful for CI pipelines)
        String value = System.getProperty(key, properties.getProperty(key));
        if (value == null) {
            throw new RuntimeException("Property '" + key + "' not found in " + CONFIG_FILE);
        }
        return value.trim();
    }

    public String getProperty(String key, String defaultValue) {
        return System.getProperty(key, properties.getProperty(key, defaultValue)).trim();
    }

    public int getIntProperty(String key) {
        return Integer.parseInt(getProperty(key));
    }

    public boolean getBooleanProperty(String key) {
        return Boolean.parseBoolean(getProperty(key));
    }

    // -------------------------------------------------------------------------
    // Typed, named accessors (avoids magic string usage in framework code)
    // -------------------------------------------------------------------------

    public String getBrowser()             { return getProperty("browser", "chrome"); }
    public boolean isHeadless()            { return getBooleanProperty("headless"); }
    public String getBaseUrl()             { return getProperty("base.url"); }

    public String getValidUsername()       { return getProperty("valid.username"); }
    public String getValidPassword()       { return getProperty("valid.password"); }
    public String getLockedUsername()      { return getProperty("locked.username"); }
    public String getProblemUsername()     { return getProperty("problem.username"); }

    public int getImplicitWait()           { return getIntProperty("implicit.wait"); }
    public int getExplicitWait()           { return getIntProperty("explicit.wait"); }
    public int getPageLoadTimeout()        { return getIntProperty("page.load.timeout"); }

    public String getExtentReportPath()    { return getProperty("extent.report.path"); }
    public String getExtentReportTitle()   { return getProperty("extent.report.title"); }
    public String getExtentReportName()    { return getProperty("extent.report.name"); }

    public String getScreenshotPath()      { return getProperty("screenshot.path"); }
    public boolean isScreenshotOnFailure() { return getBooleanProperty("screenshot.on.failure"); }

    // -------------------------------------------------------------------------
    // API configuration accessors
    // (added to support REST-Assured API layer; no existing methods changed)
    // -------------------------------------------------------------------------

    public String  getApiBaseUri()        { return getProperty("api.base.uri", "https://reqres.in"); }
    public boolean isApiLoggingEnabled()  { return getBooleanProperty("api.logging.enabled"); }
    public int     getApiTimeoutSeconds() { return getIntProperty("api.timeout.seconds"); }
}
