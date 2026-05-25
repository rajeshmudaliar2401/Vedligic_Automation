package com.saucedemo.utils;

import com.saucedemo.config.ConfigReader;
import org.apache.commons.io.FileUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * ScreenshotUtil — handles screenshot capture and file management.
 *
 * Returns the captured screenshot as a byte[] so Extent Reports can embed it
 * directly without an extra file-read cycle.
 */
public class ScreenshotUtil {

    private static final Logger log = LogManager.getLogger(ScreenshotUtil.class);
    private static final DateTimeFormatter TIMESTAMP_FORMAT =
            DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

    private ScreenshotUtil() {
        // Utility class — no instances needed
    }

    // -------------------------------------------------------------------------
    // Public API
    // -------------------------------------------------------------------------

    /**
     * Captures a screenshot and saves it to the configured directory.
     *
     * @param driver   active WebDriver instance
     * @param testName used as part of the file name
     * @return absolute file path of the saved screenshot, or empty string on failure
     */
    public static String capture(WebDriver driver, String testName) {
        if (driver == null) {
            log.warn("Cannot capture screenshot — driver is null");
            return "";
        }

        String timestamp = LocalDateTime.now().format(TIMESTAMP_FORMAT);
        String sanitisedName = testName.replaceAll("[^a-zA-Z0-9_\\-]", "_");
        String fileName = sanitisedName + "_" + timestamp + ".png";

        String screenshotDir = ConfigReader.getInstance().getScreenshotPath();
        String fullPath = screenshotDir + fileName;

        try {
            File srcFile = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            File destFile = new File(fullPath);
            FileUtils.copyFile(srcFile, destFile);
            log.info("Screenshot saved: {}", fullPath);
            return fullPath;
        } catch (IOException e) {
            log.error("Failed to save screenshot to {}: {}", fullPath, e.getMessage());
            return "";
        }
    }

    /**
     * Captures a screenshot as raw bytes — used to embed directly into Extent Reports.
     *
     * @param driver active WebDriver instance
     * @return screenshot bytes, or empty array on failure
     */
    public static byte[] captureAsBytes(WebDriver driver) {
        if (driver == null) {
            log.warn("Cannot capture screenshot bytes — driver is null");
            return new byte[0];
        }
        try {
            return ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
        } catch (Exception e) {
            log.error("Failed to capture screenshot bytes: {}", e.getMessage());
            return new byte[0];
        }
    }

    /**
     * Creates the screenshots directory if it does not already exist.
     */
    public static void ensureDirectoryExists() {
        String path = ConfigReader.getInstance().getScreenshotPath();
        File dir = new File(path);
        if (!dir.exists() && dir.mkdirs()) {
            log.info("Screenshots directory created: {}", path);
        }
    }
}
