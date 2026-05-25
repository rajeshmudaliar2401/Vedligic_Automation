package com.saucedemo.driver;

import com.saucedemo.config.ConfigReader;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

import java.time.Duration;

/**
 * DriverFactory — centralises all WebDriver creation and lifecycle management.
 *
 * Design decisions:
 *  - ThreadLocal storage supports parallel test execution.
 *  - No page class or step definition ever calls new ChromeDriver() directly.
 *  - Browser selection is driven by config.properties or a -Dbrowser JVM arg.
 */
public class DriverFactory {

    private static final Logger log = LogManager.getLogger(DriverFactory.class);
    private static final ThreadLocal<WebDriver> driverThreadLocal = new ThreadLocal<>();
    private static final ConfigReader config = ConfigReader.getInstance();

    // -------------------------------------------------------------------------
    // Public API
    // -------------------------------------------------------------------------

    /**
     * Initialises and stores a WebDriver for the current thread.
     * Called once per test class / test method depending on your hooks strategy.
     */
    public static void initDriver() {
        String browser = config.getBrowser();
        log.info("Initialising '{}' driver (headless={})", browser, config.isHeadless());

        WebDriver driver = createDriver(browser);
        configureDriver(driver);
        driverThreadLocal.set(driver);

        log.info("Driver initialised: {}", driver.getClass().getSimpleName());
    }

    /**
     * Returns the WebDriver for the current thread.
     * Throws if {@link #initDriver()} has not been called.
     */
    public static WebDriver getDriver() {
        WebDriver driver = driverThreadLocal.get();
        if (driver == null) {
            throw new IllegalStateException(
                "WebDriver not initialised for thread: " + Thread.currentThread().getName() +
                ". Ensure initDriver() is called before getDriver()."
            );
        }
        return driver;
    }

    /**
     * Quits the browser and removes the driver from ThreadLocal storage.
     * Must be called in the @AfterMethod / @AfterClass hook.
     */
    public static void quitDriver() {
        WebDriver driver = driverThreadLocal.get();
        if (driver != null) {
            try {
                driver.quit();
                log.info("Driver quit successfully.");
            } catch (Exception e) {
                log.warn("Exception while quitting driver: {}", e.getMessage());
            } finally {
                driverThreadLocal.remove();
            }
        }
    }

    // -------------------------------------------------------------------------
    // Private helpers
    // -------------------------------------------------------------------------

    private static WebDriver createDriver(String browser) {
        return switch (browser.toLowerCase().trim()) {
            case "chrome"   -> buildChromeDriver();
            case "firefox"  -> buildFirefoxDriver();
            case "edge"     -> buildEdgeDriver();
            default -> throw new IllegalArgumentException(
                "Unsupported browser: '" + browser + "'. Supported: chrome, firefox, edge"
            );
        };
    }

    private static WebDriver buildChromeDriver() {
        WebDriverManager.chromedriver().setup();
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--start-maximized");
        options.addArguments("--disable-notifications");
        options.addArguments("--disable-extensions");
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");
        options.addArguments("--remote-allow-origins=*");
        if (config.isHeadless()) {
            options.addArguments("--headless=new");
            options.addArguments("--window-size=1920,1080");
        }
        return new ChromeDriver(options);
    }

    private static WebDriver buildFirefoxDriver() {
        WebDriverManager.firefoxdriver().setup();
        FirefoxOptions options = new FirefoxOptions();
        if (config.isHeadless()) {
            options.addArguments("--headless");
            options.addArguments("--width=1920");
            options.addArguments("--height=1080");
        }
        return new FirefoxDriver(options);
    }

    private static WebDriver buildEdgeDriver() {
        WebDriverManager.edgedriver().setup();
        EdgeOptions options = new EdgeOptions();
        options.addArguments("--start-maximized");
        if (config.isHeadless()) {
            options.addArguments("--headless=new");
            options.addArguments("--window-size=1920,1080");
        }
        return new EdgeDriver(options);
    }

    private static void configureDriver(WebDriver driver) {
        driver.manage().timeouts().implicitlyWait(
            Duration.ofSeconds(config.getImplicitWait()));
        driver.manage().timeouts().pageLoadTimeout(
            Duration.ofSeconds(config.getPageLoadTimeout()));
        driver.manage().window().maximize();
    }
}
