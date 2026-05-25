package com.saucedemo.hooks;

import com.saucedemo.config.ConfigReader;
import com.saucedemo.driver.DriverFactory;
import com.saucedemo.listeners.TestListener;
import com.saucedemo.pages.LoginPage;
import com.saucedemo.utils.ScreenshotUtil;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Listeners;

/**
 * BaseTest — abstract parent of all test classes.
 *
 * Responsibilities:
 *  - Initialise and tear down the WebDriver via DriverFactory.
 *  - Expose convenience methods (getDriver, getLoginPage) to subclasses.
 *  - Register TestListener for Extent Reports integration.
 *
 * Rules enforced here:
 *  - No raw Selenium calls in this class.
 *  - No browser-specific logic — that belongs in DriverFactory.
 *  - Test classes never call DriverFactory.initDriver() directly.
 */
@Listeners(TestListener.class)
public abstract class BaseTest {

    private static final Logger log = LogManager.getLogger(BaseTest.class);
    protected final ConfigReader config = ConfigReader.getInstance();

    // -------------------------------------------------------------------------
    // Hooks
    // -------------------------------------------------------------------------

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        log.info("Setting up test — initialising WebDriver");
        ScreenshotUtil.ensureDirectoryExists();
        DriverFactory.initDriver();
        navigateToBaseUrl();
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        log.info("Tearing down test — quitting WebDriver");
        DriverFactory.quitDriver();
    }

    // -------------------------------------------------------------------------
    // Convenience accessors for subclasses
    // -------------------------------------------------------------------------

    protected WebDriver getDriver() {
        return DriverFactory.getDriver();
    }

    /**
     * Returns a LoginPage pre-bound to the current driver thread.
     * Use as the entry point for all test flows.
     */
    protected LoginPage getLoginPage() {
        return new LoginPage(getDriver());
    }

    // -------------------------------------------------------------------------
    // Private helpers
    // -------------------------------------------------------------------------

    private void navigateToBaseUrl() {
        String url = config.getBaseUrl();
        log.info("Navigating to base URL: {}", url);
        getDriver().get(url);
    }
}
