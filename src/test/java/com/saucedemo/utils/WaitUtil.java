package com.saucedemo.utils;

import com.saucedemo.config.ConfigReader;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * WaitUtil — all explicit-wait logic lives here.
 *
 * Every public method is a named, intent-revealing wait. No page class or
 * test class should call Thread.sleep() or construct their own WebDriverWait.
 */
public class WaitUtil {

    private static final Logger log = LogManager.getLogger(WaitUtil.class);
    private final WebDriverWait wait;
    private final WebDriver driver;

    public WaitUtil(WebDriver driver) {
        this.driver = driver;
        int timeout = ConfigReader.getInstance().getExplicitWait();
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(timeout));
    }

    // -------------------------------------------------------------------------
    // Element state waits
    // -------------------------------------------------------------------------

    public WebElement waitForElementToBeVisible(WebElement element) {
        log.debug("Waiting for element to be visible");
        return wait.until(ExpectedConditions.visibilityOf(element));
    }

    public WebElement waitForElementToBeClickable(WebElement element) {
        log.debug("Waiting for element to be clickable");
        return wait.until(ExpectedConditions.elementToBeClickable(element));
    }

    public boolean waitForElementToBeInvisible(WebElement element) {
        log.debug("Waiting for element to be invisible");
        return wait.until(ExpectedConditions.invisibilityOf(element));
    }

    public WebElement waitForElementToContainText(WebElement element, String text) {
        log.debug("Waiting for element to contain text: {}", text);
        wait.until(ExpectedConditions.textToBePresentInElement(element, text));
        return element;
    }

    // -------------------------------------------------------------------------
    // URL / title waits
    // -------------------------------------------------------------------------

    public boolean waitForUrlToContain(String urlFragment) {
        log.debug("Waiting for URL to contain: {}", urlFragment);
        return wait.until(ExpectedConditions.urlContains(urlFragment));
    }

    public boolean waitForTitleToContain(String titleFragment) {
        log.debug("Waiting for title to contain: {}", titleFragment);
        return wait.until(ExpectedConditions.titleContains(titleFragment));
    }

    // -------------------------------------------------------------------------
    // Page load wait
    // -------------------------------------------------------------------------

    public void waitForPageLoad() {
        log.debug("Waiting for page to fully load (document.readyState == 'complete')");
        wait.until(webDriver -> {
            String state = ((JavascriptExecutor) webDriver)
                    .executeScript("return document.readyState").toString();
            return "complete".equals(state);
        });
    }

    // -------------------------------------------------------------------------
    // Custom duration wait
    // -------------------------------------------------------------------------

    public WebElement waitWithCustomTimeout(WebElement element, int timeoutSeconds) {
        log.debug("Waiting up to {} seconds for element", timeoutSeconds);
        WebDriverWait customWait = new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds));
        return customWait.until(ExpectedConditions.visibilityOf(element));
    }
}
