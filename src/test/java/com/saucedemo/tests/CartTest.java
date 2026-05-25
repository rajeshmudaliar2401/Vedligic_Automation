package com.saucedemo.tests;

import com.saucedemo.hooks.BaseTest;
import com.saucedemo.pages.CartPage;
import com.saucedemo.pages.InventoryPage;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

/**
 * CartTest — validates add-to-cart, cart state, and cart navigation.
 *
 * All tests start from the inventory page (after login) using @BeforeMethod
 * defined in this class, which runs after BaseTest's @BeforeMethod.
 */
public class CartTest extends BaseTest {

    private InventoryPage inventoryPage;

    @BeforeMethod(alwaysRun = true, dependsOnMethods = "setUp")
    public void loginAndLandOnInventory() {
        inventoryPage = getLoginPage()
                .login(config.getValidUsername(), config.getValidPassword());
    }

    // =========================================================================
    // Add to cart
    // =========================================================================

    @Test(description = "Adding one item should show badge count of 1 on the cart icon")
    public void testAddSingleItemToCart() {
        inventoryPage.addBackpackToCart();

        Assert.assertEquals(inventoryPage.getCartItemCount(), "1",
                "Cart badge should show count 1 after adding one item");
    }

    @Test(description = "Adding two different items should show badge count of 2")
    public void testAddMultipleItemsToCart() {
        inventoryPage
                .addBackpackToCart()
                .addBikeLightToCart();

        Assert.assertEquals(inventoryPage.getCartItemCount(), "2",
                "Cart badge should show count 2 after adding two items");
    }

    @Test(description = "Cart page should contain the correct item name after adding to cart")
    public void testCartContainsCorrectItem() {
        inventoryPage.addBackpackToCart();
        CartPage cartPage = inventoryPage.goToCart();

        Assert.assertTrue(cartPage.isCartPageDisplayed(),
                "Cart page should be displayed");
        Assert.assertTrue(cartPage.isItemInCart("Sauce Labs Backpack"),
                "Cart should contain 'Sauce Labs Backpack'");
    }

    @Test(description = "Cart should show correct count for multiple products")
    public void testCartShowsMultipleItems() {
        inventoryPage
                .addBackpackToCart()
                .addBikeLightToCart()
                .addBoltTShirtToCart();

        CartPage cartPage = inventoryPage.goToCart();

        Assert.assertEquals(cartPage.getCartItemCount(), 3,
                "Cart page should list 3 items");
        Assert.assertTrue(cartPage.isItemInCart("Sauce Labs Backpack"),
                "Cart should contain backpack");
        Assert.assertTrue(cartPage.isItemInCart("Sauce Labs Bike Light"),
                "Cart should contain bike light");
        Assert.assertTrue(cartPage.isItemInCart("Sauce Labs Bolt T-Shirt"),
                "Cart should contain bolt t-shirt");
    }

    @Test(description = "Clicking 'Continue Shopping' from cart returns user to inventory")
    public void testContinueShoppingFromCart() {
        inventoryPage.addBackpackToCart();
        CartPage cartPage = inventoryPage.goToCart();
        InventoryPage inventoryPageAgain = cartPage.continueShopping();

        Assert.assertTrue(inventoryPageAgain.isInventoryPageDisplayed(),
                "Inventory page should be displayed after continuing shopping");
    }

    @Test(description = "Inventory page should list at least 6 products")
    public void testInventoryHasSixProducts() {
        Assert.assertEquals(inventoryPage.getInventoryItemCount(), 6,
                "Inventory page should display 6 products");
    }

    @Test(description = "Product sort by Name (Z to A) should reorder items")
    public void testSortProductsZtoA() {
        inventoryPage.sortBy("Name (Z to A)");

        java.util.List<String> names = inventoryPage.getAllProductNames();
        Assert.assertFalse(names.isEmpty(), "Product list should not be empty after sorting");

        // Verify last item alphabetically is the first displayed (Z→A check on top item)
        Assert.assertEquals(names.get(0), "Sauce Labs T-Shirt (Red)",
                "First product in Z-to-A order should be 'Sauce Labs T-Shirt (Red)'");
    }
}
