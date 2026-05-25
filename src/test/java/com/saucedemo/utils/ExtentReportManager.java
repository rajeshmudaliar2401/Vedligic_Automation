package com.saucedemo.utils;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import com.saucedemo.config.ConfigReader;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;

/**
 * ExtentReportManager — singleton that owns the ExtentReports instance.
 *
 * Each thread gets its own ExtentTest via ThreadLocal, making this
 * safe for parallel test execution.
 */
public class ExtentReportManager {

    private static final Logger log = LogManager.getLogger(ExtentReportManager.class);
    private static ExtentReports extentReports;
    private static final ThreadLocal<ExtentTest> extentTestThreadLocal = new ThreadLocal<>();

    private ExtentReportManager() {}

    // -------------------------------------------------------------------------
    // Initialisation (called once in the suite-level hook)
    // -------------------------------------------------------------------------

    public static synchronized ExtentReports getInstance() {
        if (extentReports == null) {
            extentReports = createExtentReports();
        }
        return extentReports;
    }

    private static ExtentReports createExtentReports() {
        ConfigReader config = ConfigReader.getInstance();

        // Ensure report directory exists
        String reportPath = config.getExtentReportPath();
        new File(reportPath).getParentFile().mkdirs();

        ExtentSparkReporter sparkReporter = new ExtentSparkReporter(reportPath);
        sparkReporter.config().setTheme(Theme.DARK);
        sparkReporter.config().setDocumentTitle(config.getExtentReportTitle());
        sparkReporter.config().setReportName(config.getExtentReportName());
        sparkReporter.config().setEncoding("UTF-8");

        ExtentReports reports = new ExtentReports();
        reports.attachReporter(sparkReporter);
        reports.setSystemInfo("OS", System.getProperty("os.name"));
        reports.setSystemInfo("Java Version", System.getProperty("java.version"));
        reports.setSystemInfo("Browser", config.getBrowser());
        reports.setSystemInfo("Base URL", config.getBaseUrl());

        log.info("Extent Reports initialised. Report path: {}", reportPath);
        return reports;
    }

    // -------------------------------------------------------------------------
    // Per-test ExtentTest management
    // -------------------------------------------------------------------------

    public static ExtentTest createTest(String testName) {
        ExtentTest test = getInstance().createTest(testName);
        extentTestThreadLocal.set(test);
        return test;
    }

    public static ExtentTest createTest(String testName, String description) {
        ExtentTest test = getInstance().createTest(testName, description);
        extentTestThreadLocal.set(test);
        return test;
    }

    public static ExtentTest getTest() {
        return extentTestThreadLocal.get();
    }

    public static void removeTest() {
        extentTestThreadLocal.remove();
    }

    // -------------------------------------------------------------------------
    // Flush (called once in the suite teardown hook)
    // -------------------------------------------------------------------------

    public static void flushReports() {
        if (extentReports != null) {
            extentReports.flush();
            log.info("Extent Reports flushed.");
        }
    }
}
