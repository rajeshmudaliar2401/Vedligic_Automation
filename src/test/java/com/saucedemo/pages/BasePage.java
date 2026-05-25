package com.saucedemo.pages;

import com.saucedemo.config.ConfigReader;
import com.saucedemo.utils.WaitUtil;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.Select;

/**
 * BasePage — abstract parent of every page object.
 *
 * Responsibilities:
 *  - Initialise PageFactory for the concrete page.
 *  - Expose reusable, low-level Selenium actions (click, type, select, scroll…).
 *  - All actions are logged and wait-aware via WaitUtil.
 *
 * Rules:
 *  - NEVER expose raw WebElement lists or By locators outside this package.
 *  - Child page classes only call the business-level methods defined in them
 *    or these protected utility methods.
 */
public abstract class BasePage {

    protected final WebDriver driver;
    protected final WaitUtil waitUtil;
    protected final ConfigReader config;
    private static final Logger log = LogManager.getLogger(BasePage.class);

    protected BasePage(WebDriver driver) {
        this.driver   = driver;
        this.waitUtil = new WaitUtil(driver);
        this.config   = ConfigReader.getInstance();
        PageFactory.initElements(driver, this);
    }

    // -------------------------------------------------------------------------
    // Core browser actions
    // -------------------------------------------------------------------------

    protected void click(WebElement element) {
        waitUtil.waitForElementToBeClickable(element);
        log.debug("Clicking element: {}", element);
        element.click();
    }

    protected void type(WebElement element, String text) {
        waitUtil.waitForElementToBeVisible(element);
        log.debug("Typing '{}' into element", text);
        element.clear();
        element.sendKeys(text);
    }

    protected String getText(WebElement element) {
        waitUtil.waitForElementToBeVisible(element);
        return element.getText().trim();
    }

    protected boolean isDisplayed(WebElement element) {
        try {
            return element.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    protected void selectByVisibleText(WebElement element, String text) {
        waitUtil.waitForElementToBeVisible(element);
        log.debug("Selecting '{}' from dropdown", text);
        new Select(element).selectByVisibleText(text);
    }

    protected void scrollIntoView(WebElement element) {
        log.debug("Scrolling element into view");
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", element);
    }

    protected void jsClick(WebElement element) {
        log.debug("JS click on element");
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
    }

    protected void hoverOver(WebElement element) {
        waitUtil.waitForElementToBeVisible(element);
        new Actions(driver).moveToElement(element).perform();
    }

    // -------------------------------------------------------------------------
    // Page-level helpers
    // -------------------------------------------------------------------------

    public String getPageTitle() {
        return driver.getTitle();
    }

    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }

    protected void navigateTo(String url) {
        log.info("Navigating to: {}", url);
        driver.get(url);
    }

    protected void waitForPageToLoad() {
        waitUtil.waitForPageLoad();
    }
}
