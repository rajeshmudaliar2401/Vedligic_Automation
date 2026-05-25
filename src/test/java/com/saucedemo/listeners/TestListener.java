package com.saucedemo.listeners;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.Status;
import com.saucedemo.driver.DriverFactory;
import com.saucedemo.utils.ExtentReportManager;
import com.saucedemo.utils.ScreenshotUtil;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.util.Base64;

/**
 * TestListener — integrates TestNG lifecycle events with Extent Reports.
 *
 * Responsibilities:
 *  - Create an ExtentTest node on test start.
 *  - Log PASS / FAIL / SKIP with appropriate messages.
 *  - Embed a Base64 screenshot into the report on failure.
 *  - Flush the report when the suite finishes.
 */
public class TestListener implements ITestListener {

    private static final Logger log = LogManager.getLogger(TestListener.class);

    // -------------------------------------------------------------------------
    // Suite-level hooks
    // -------------------------------------------------------------------------

    @Override
    public void onStart(ITestContext context) {
        log.info("====== Test Suite Started: {} ======", context.getName());
        ExtentReportManager.getInstance(); // eagerly initialise
    }

    @Override
    public void onFinish(ITestContext context) {
        log.info("====== Test Suite Finished: {} ======", context.getName());
        ExtentReportManager.flushReports();
    }

    // -------------------------------------------------------------------------
    // Test-level hooks
    // -------------------------------------------------------------------------

    @Override
    public void onTestStart(ITestResult result) {
        String testName = getFullTestName(result);
        log.info("--- Test Started: {} ---", testName);

        String description = result.getMethod().getDescription();
        ExtentTest test = (description != null && !description.isEmpty())
                ? ExtentReportManager.createTest(testName, description)
                : ExtentReportManager.createTest(testName);

        test.assignCategory(result.getTestClass().getName()
                .substring(result.getTestClass().getName().lastIndexOf('.') + 1));
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        log.info("✔ PASSED: {}", getFullTestName(result));
        ExtentTest test = ExtentReportManager.getTest();
        if (test != null) {
            test.log(Status.PASS, "Test passed successfully.");
        }
    }

    @Override
    public void onTestFailure(ITestResult result) {
        String testName = getFullTestName(result);
        log.error("✘ FAILED: {} — {}", testName, result.getThrowable().getMessage());

        ExtentTest test = ExtentReportManager.getTest();
        if (test == null) return;

        test.log(Status.FAIL, result.getThrowable());

        // Embed screenshot in report
        try {
            WebDriver driver = DriverFactory.getDriver();
            byte[] screenshotBytes = ScreenshotUtil.captureAsBytes(driver);
            if (screenshotBytes.length > 0) {
                String base64 = Base64.getEncoder().encodeToString(screenshotBytes);
                test.fail("Screenshot at failure:",
                        MediaEntityBuilder.createScreenCaptureFromBase64String(base64).build());
            }
        } catch (Exception e) {
            log.warn("Could not attach screenshot to report: {}", e.getMessage());
        }
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        log.warn("⚠ SKIPPED: {}", getFullTestName(result));
        ExtentTest test = ExtentReportManager.getTest();
        if (test != null) {
            test.log(Status.SKIP,
                    result.getThrowable() != null ? result.getThrowable() : new Exception("Test skipped"));
        }
    }

    // -------------------------------------------------------------------------
    // Private helpers
    // -------------------------------------------------------------------------

    private String getFullTestName(ITestResult result) {
        return result.getTestClass().getRealClass().getSimpleName()
                + " :: " + result.getMethod().getMethodName();
    }
}
