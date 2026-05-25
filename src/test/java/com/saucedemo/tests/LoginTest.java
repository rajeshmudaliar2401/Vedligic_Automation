package com.saucedemo.tests;

import com.saucedemo.hooks.BaseTest;
import com.saucedemo.pages.InventoryPage;
import com.saucedemo.pages.LoginPage;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

/**
 * LoginTest — covers all login-related test scenarios.
 *
 * Each test:
 *  - Is independent (setup/teardown in BaseTest @BeforeMethod / @AfterMethod).
 *  - Uses Page Objects exclusively — no raw Selenium calls.
 *  - Has a meaningful description for Extent Reports.
 */
public class LoginTest extends BaseTest {

    // =========================================================================
    // Happy path
    // =========================================================================

    @Test(description = "Standard user should be able to log in and land on the inventory page")
    public void testSuccessfulLogin() {
        InventoryPage inventoryPage = getLoginPage()
                .login(config.getValidUsername(), config.getValidPassword());

        Assert.assertTrue(inventoryPage.isInventoryPageDisplayed(),
                "Inventory page should be displayed after successful login");
        Assert.assertEquals(inventoryPage.getPageHeading(), "Products",
                "Page heading should be 'Products'");
        Assert.assertTrue(inventoryPage.getCurrentUrl().contains("inventory.html"),
                "URL should contain 'inventory.html' after login");
    }

    @Test(description = "Login page should be displayed when navigating to base URL")
    public void testLoginPageIsDisplayed() {
        LoginPage loginPage = getLoginPage();

        Assert.assertTrue(loginPage.isLoginPageDisplayed(),
                "Login page (logo) should be visible on the home page");
    }

    // =========================================================================
    // Failure scenarios
    // =========================================================================

    @Test(description = "Locked-out user should see an error message, not the inventory page")
    public void testLockedOutUserCannotLogin() {
        LoginPage loginPage = getLoginPage()
                .loginExpectingFailure(config.getLockedUsername(), config.getValidPassword());

        Assert.assertTrue(loginPage.isErrorDisplayed(),
                "Error message should be displayed for locked-out user");
        Assert.assertTrue(loginPage.getErrorMessage().contains("locked out"),
                "Error text should mention the account is locked out. Actual: "
                        + loginPage.getErrorMessage());
    }

    @Test(description = "Invalid username should display an authentication error")
    public void testInvalidUsernameShowsError() {
        LoginPage loginPage = getLoginPage()
                .loginExpectingFailure("invalid_user_xyz", config.getValidPassword());

        Assert.assertTrue(loginPage.isErrorDisplayed(),
                "Error message should be displayed for invalid username");
        Assert.assertTrue(loginPage.getErrorMessage().contains("Username and password do not match"),
                "Error should reference credential mismatch. Actual: " + loginPage.getErrorMessage());
    }

    @Test(description = "Invalid password should display an authentication error")
    public void testInvalidPasswordShowsError() {
        LoginPage loginPage = getLoginPage()
                .loginExpectingFailure(config.getValidUsername(), "wrongpassword");

        Assert.assertTrue(loginPage.isErrorDisplayed(),
                "Error message should be displayed for invalid password");
        Assert.assertTrue(loginPage.getErrorMessage().contains("Username and password do not match"),
                "Error should reference credential mismatch. Actual: " + loginPage.getErrorMessage());
    }

    @Test(description = "Empty credentials should prompt the user to enter a username")
    public void testEmptyCredentialsShowsError() {
        LoginPage loginPage = getLoginPage()
                .loginExpectingFailure("", "");

        Assert.assertTrue(loginPage.isErrorDisplayed(),
                "Error message should be displayed for empty credentials");
        Assert.assertTrue(loginPage.getErrorMessage().contains("Username is required"),
                "Error should request a username. Actual: " + loginPage.getErrorMessage());
    }

    @Test(description = "Empty password field should prompt the user to enter a password")
    public void testEmptyPasswordShowsError() {
        LoginPage loginPage = getLoginPage()
                .loginExpectingFailure(config.getValidUsername(), "");

        Assert.assertTrue(loginPage.isErrorDisplayed(),
                "Error message should be displayed for missing password");
        Assert.assertTrue(loginPage.getErrorMessage().contains("Password is required"),
                "Error should request a password. Actual: " + loginPage.getErrorMessage());
    }

    // =========================================================================
    // Parametrised test via @DataProvider
    // =========================================================================

    @DataProvider(name = "invalidCredentials")
    public Object[][] invalidCredentialsProvider() {
        return new Object[][]{
            {"wrong_user", "secret_sauce",  "Username and password do not match"},
            {"standard_user", "wrong_pass", "Username and password do not match"},
            {"",             "secret_sauce", "Username is required"},
            {"standard_user", "",            "Password is required"},
        };
    }

    @Test(
        dataProvider = "invalidCredentials",
        description  = "Parametrised: various invalid credential combinations should show errors"
    )
    public void testLoginWithInvalidCredentials(String username, String password, String expectedError) {
        LoginPage loginPage = getLoginPage()
                .loginExpectingFailure(username, password);

        Assert.assertTrue(loginPage.isErrorDisplayed(),
                "Error message should be visible for: " + username + " / " + password);
        Assert.assertTrue(loginPage.getErrorMessage().contains(expectedError),
                "Expected error to contain: '" + expectedError
                        + "' but got: '" + loginPage.getErrorMessage() + "'");
    }

    // =========================================================================
    // Logout
    // =========================================================================

    @Test(description = "Logged-in user should be returned to login page after logout")
    public void testLogout() {
        LoginPage loginPageAfterLogout = getLoginPage()
                .login(config.getValidUsername(), config.getValidPassword())
                .logout();

        Assert.assertTrue(loginPageAfterLogout.isLoginPageDisplayed(),
                "Login page should be displayed after logout");
        Assert.assertTrue(loginPageAfterLogout.getCurrentUrl().equals(config.getBaseUrl() + "/"),
                "URL should return to the base URL after logout");
    }
}
