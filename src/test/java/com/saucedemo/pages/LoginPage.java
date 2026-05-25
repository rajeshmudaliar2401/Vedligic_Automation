package com.saucedemo.pages;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

/**
 * LoginPage — encapsulates all interactions with https://www.saucedemo.com (login screen).
 *
 * Locators are declared with @FindBy / PageFactory (POM standard).
 * No raw driver calls ever appear outside this class.
 */
public class LoginPage extends BasePage {

    private static final Logger log = LogManager.getLogger(LoginPage.class);

    // -------------------------------------------------------------------------
    // Locators via @FindBy (PageFactory)
    // -------------------------------------------------------------------------

    @FindBy(id = "user-name")
    private WebElement usernameField;

    @FindBy(id = "password")
    private WebElement passwordField;

    @FindBy(id = "login-button")
    private WebElement loginButton;

    @FindBy(css = "[data-test='error']")
    private WebElement errorMessage;

    @FindBy(css = ".login_logo")
    private WebElement loginLogo;

    // -------------------------------------------------------------------------
    // Constructor
    // -------------------------------------------------------------------------

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    // -------------------------------------------------------------------------
    // Business-level actions
    // -------------------------------------------------------------------------

    /**
     * Opens the SauceDemo home / login page.
     */
    public LoginPage open() {
        navigateTo(config.getBaseUrl());
        log.info("Navigated to login page: {}", config.getBaseUrl());
        return this;
    }

    /**
     * Completes the full login flow.
     *
     * @return InventoryPage — the page that appears after a successful login.
     */
    public InventoryPage login(String username, String password) {
        log.info("Attempting login with username: {}", username);
        type(usernameField, username);
        type(passwordField, password);
        click(loginButton);
        return new InventoryPage(driver);
    }

    /**
     * Enters credentials and clicks login — used when the result may be an error.
     */
    public LoginPage loginExpectingFailure(String username, String password) {
        log.info("Attempting login (expecting failure) with username: {}", username);
        type(usernameField, username);
        type(passwordField, password);
        click(loginButton);
        return this;
    }

    // -------------------------------------------------------------------------
    // State queries (used in assertions)
    // -------------------------------------------------------------------------

    public boolean isLoginPageDisplayed() {
        return isDisplayed(loginLogo);
    }

    public String getErrorMessage() {
        return getText(errorMessage);
    }

    public boolean isErrorDisplayed() {
        return isDisplayed(errorMessage);
    }
}
