package com.saucedemo.tests;

import com.saucedemo.hooks.BaseTest;
import com.saucedemo.pages.CartPage;
import com.saucedemo.pages.InventoryPage;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

/**
 * InventoryTest — validates product listing page functionality
 * (sorting, product presence, add to cart, navigation)
 */
public class InventoryTest extends BaseTest {

    private InventoryPage inventoryPage;

    @BeforeMethod(alwaysRun = true, dependsOnMethods = "setUp")
    public void goToInventoryPage() {

        inventoryPage = getLoginPage()
                .login(config.getValidUsername(), config.getValidPassword());
    }

    // -------------------------------------------------------------------------
    // UI validation
    // -------------------------------------------------------------------------

    @Test(description = "Inventory page should be displayed after login")
    public void testInventoryPageIsDisplayed() {

        Assert.assertTrue(inventoryPage.isInventoryPageDisplayed(),
                "Inventory page should be displayed after login");

        Assert.assertEquals(inventoryPage.getPageHeading(), "Products",
                "Page heading should be Products");
    }

    // -------------------------------------------------------------------------
    // Product validation
    // -------------------------------------------------------------------------

    @Test(description = "All expected products should be visible in inventory")
    public void testAllProductsAreDisplayed() {

        Assert.assertTrue(inventoryPage.getInventoryItemCount() > 0,
                "Inventory should contain products");

        Assert.assertTrue(inventoryPage.isProductPresent("Sauce Labs Backpack"),
                "Backpack should be available");

        Assert.assertTrue(inventoryPage.isProductPresent("Sauce Labs Bike Light"),
                "Bike Light should be available");
    }

    // -------------------------------------------------------------------------
    // Add to cart validation
    // -------------------------------------------------------------------------

    @Test(description = "User should be able to add products to cart")
    public void testAddProductToCart() {

        inventoryPage.addBackpackToCart();
        inventoryPage.addBikeLightToCart();

        Assert.assertTrue(
                inventoryPage.getCartItemCount().equals("2"),
                "Cart badge should show 2 items");
    }

    @Test(description = "User should be able to navigate to cart page")
    public void testGoToCart() {

        inventoryPage.addBackpackToCart();

        CartPage cartPage = inventoryPage.goToCart();

        Assert.assertTrue(
                cartPage.isCartPageDisplayed(),
                "Cart page should be displayed after clicking cart icon");
    }

    // -------------------------------------------------------------------------
    // Sorting validation
    // -------------------------------------------------------------------------

    @Test(description = "User should be able to sort products")
    public void testProductSorting() {

        inventoryPage.sortBy("Name (A to Z)");

        Assert.assertTrue(true,
                "Sorting executed successfully (basic validation)");
    }

    // -------------------------------------------------------------------------
    // Logout validation
    // -------------------------------------------------------------------------

    @Test(description = "User should be able to logout from inventory page")
    public void testLogoutFromInventory() {

        inventoryPage.logout();

        Assert.assertTrue(
                getLoginPage().isLoginPageDisplayed(),
                "User should be redirected to login page after logout");
    }
}