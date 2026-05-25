package com.saucedemo.tests;

import com.saucedemo.hooks.BaseTest;
import com.saucedemo.models.CheckoutDetails;
import com.saucedemo.pages.CartPage;
import com.saucedemo.pages.CheckoutPage;
import com.saucedemo.pages.InventoryPage;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

/**
 * CheckoutTest — validates the complete checkout flow.
 *
 * Flow under test:
 *   Login → Add to Cart → Cart → Checkout Step 1 → Checkout Step 2 → Confirmation
 */
public class CheckoutTest extends BaseTest {

    private InventoryPage inventoryPage;
    private CartPage cartPage;

    @BeforeMethod(alwaysRun = true, dependsOnMethods = "setUp")
    public void loginAndAddItemToCart() {
        inventoryPage = getLoginPage()
                .login(config.getValidUsername(), config.getValidPassword());

        inventoryPage.addBackpackToCart();
        cartPage = inventoryPage.goToCart();
    }

    // =========================================================================
    // Happy path — full checkout
    // =========================================================================

    @Test(description = "Complete checkout flow should end with an order confirmation screen")
    public void testCompleteCheckoutFlow() {
        CheckoutDetails details = CheckoutDetails.valid();

        CheckoutPage checkoutPage = cartPage
                .proceedToCheckout()
                .enterShippingDetails(details.getFirstName(), details.getLastName(), details.getPostalCode())
                .finishCheckout();

        Assert.assertTrue(checkoutPage.isOrderComplete(),
                "Order confirmation header should read 'Thank you for your order!'");
        Assert.assertEquals(checkoutPage.getConfirmationHeader(), "Thank you for your order!",
                "Confirmation header text mismatch");
    }

    @Test(description = "Checkout step 1 should be displayed when navigating from cart")
    public void testCheckoutStep1IsDisplayed() {
        CheckoutPage checkoutPage = cartPage.proceedToCheckout();

        Assert.assertTrue(checkoutPage.isCheckoutStep1Displayed(),
                "Checkout step 1 (information form) should be displayed");
        Assert.assertTrue(checkoutPage.getCurrentUrl().contains("checkout-step-one"),
                "URL should contain 'checkout-step-one'");
    }

    @Test(description = "Checkout step 2 overview should list the correct number of items")
    public void testCheckoutStep2ShowsOrderSummary() {
        CheckoutDetails details = CheckoutDetails.valid();

        CheckoutPage checkoutPage = cartPage
                .proceedToCheckout()
                .enterShippingDetails(details.getFirstName(), details.getLastName(), details.getPostalCode());

        Assert.assertTrue(checkoutPage.isCheckoutStep2Displayed(),
                "Checkout step 2 (overview) should be displayed after entering shipping info");
        Assert.assertEquals(checkoutPage.getOverviewItemCount(), 1,
                "Overview should list 1 item (the backpack)");
    }

    @Test(description = "Confirmation screen should allow the user to navigate back to products")
    public void testBackToProductsAfterOrderCompletion() {
        CheckoutDetails details = CheckoutDetails.valid();

        InventoryPage inventoryAfterOrder = cartPage
                .proceedToCheckout()
                .enterShippingDetails(details.getFirstName(), details.getLastName(), details.getPostalCode())
                .finishCheckout()
                .backToProducts();

        Assert.assertTrue(inventoryAfterOrder.isInventoryPageDisplayed(),
                "Inventory page should be displayed after returning from order confirmation");
    }

    // =========================================================================
    // Validation — missing fields
    // =========================================================================

    @Test(description = "Checkout with missing postal code should display a validation error")
    public void testCheckoutWithMissingPostalCode() {
        CheckoutDetails incomplete = CheckoutDetails.withMissingPostalCode();

        CheckoutPage checkoutPage = cartPage
                .proceedToCheckout()
                .enterShippingDetails(incomplete.getFirstName(), incomplete.getLastName(), incomplete.getPostalCode());

        Assert.assertTrue(checkoutPage.isCheckoutErrorDisplayed(),
                "A validation error should appear when postal code is missing");
        Assert.assertTrue(checkoutPage.getCheckoutErrorMessage().contains("Postal Code is required"),
                "Error should mention postal code requirement. Actual: "
                        + checkoutPage.getCheckoutErrorMessage());
    }

    @Test(description = "Checkout with missing first name should display a validation error")
    public void testCheckoutWithMissingFirstName() {
        CheckoutPage checkoutPage = cartPage
                .proceedToCheckout()
                .enterShippingDetails("", "Doe", "411001");

        Assert.assertTrue(checkoutPage.isCheckoutErrorDisplayed(),
                "A validation error should appear when first name is missing");
        Assert.assertTrue(checkoutPage.getCheckoutErrorMessage().contains("First Name is required"),
                "Error should mention first name requirement. Actual: "
                        + checkoutPage.getCheckoutErrorMessage());
    }

    // =========================================================================
    // Multi-item checkout
    // =========================================================================

    @Test(description = "Checkout overview should reflect all items added to cart before checkout")
    public void testCheckoutWithMultipleItems() {
        // Add a second item on top of the backpack already in cart
        InventoryPage backToInventory = cartPage.continueShopping();
        backToInventory.addBikeLightToCart();
        CartPage updatedCart = backToInventory.goToCart();

        CheckoutDetails details = CheckoutDetails.valid();

        CheckoutPage checkoutPage = updatedCart
                .proceedToCheckout()
                .enterShippingDetails(details.getFirstName(), details.getLastName(), details.getPostalCode());

        Assert.assertEquals(checkoutPage.getOverviewItemCount(), 2,
                "Overview should show 2 items (backpack + bike light)");
        Assert.assertTrue(checkoutPage.isCheckoutStep2Displayed(),
                "Checkout step 2 should be displayed");
    }
}
