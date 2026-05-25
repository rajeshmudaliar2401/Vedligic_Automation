package com.saucedemo.pages;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

import java.util.List;
import java.util.stream.Collectors;

/**
 * CartPage — represents the shopping cart (/cart.html).
 */
public class CartPage extends BasePage {

    private static final Logger log = LogManager.getLogger(CartPage.class);

    // -------------------------------------------------------------------------
    // Locators
    // -------------------------------------------------------------------------

    @FindBy(className = "title")
    private WebElement pageTitle;

    @FindBy(css = ".cart_item")
    private List<WebElement> cartItems;

    @FindBy(css = ".inventory_item_name")
    private List<WebElement> cartItemNames;

    @FindBy(css = ".inventory_item_price")
    private List<WebElement> cartItemPrices;

    @FindBy(id = "checkout")
    private WebElement checkoutButton;

    @FindBy(id = "continue-shopping")
    private WebElement continueShoppingButton;

    @FindBy(css = ".cart_quantity")
    private List<WebElement> cartQuantities;

    // -------------------------------------------------------------------------
    // Constructor
    // -------------------------------------------------------------------------

    public CartPage(WebDriver driver) {
        super(driver);
    }

    // -------------------------------------------------------------------------
    // Business-level actions
    // -------------------------------------------------------------------------

    public CheckoutPage proceedToCheckout() {
        log.info("Proceeding to checkout");
        click(checkoutButton);
        return new CheckoutPage(driver);
    }

    public InventoryPage continueShopping() {
        log.info("Continuing shopping");
        click(continueShoppingButton);
        return new InventoryPage(driver);
    }

    // -------------------------------------------------------------------------
    // State queries
    // -------------------------------------------------------------------------

    public boolean isCartPageDisplayed() {
        return isDisplayed(pageTitle) && getText(pageTitle).equalsIgnoreCase("Your Cart");
    }

    public int getCartItemCount() {
        return cartItems.size();
    }

    public List<String> getCartItemNames() {
        return cartItemNames.stream()
                .map(WebElement::getText)
                .collect(Collectors.toList());
    }

    public boolean isItemInCart(String productName) {
        return getCartItemNames().stream()
                .anyMatch(name -> name.equalsIgnoreCase(productName));
    }

    public String getFirstItemName() {
        if (cartItemNames.isEmpty()) return "";
        return getText(cartItemNames.get(0));
    }
}
