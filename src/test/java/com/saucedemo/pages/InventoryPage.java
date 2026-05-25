package com.saucedemo.pages;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

import java.util.List;
import java.util.stream.Collectors;

/**
 * InventoryPage — represents the products listing page (/inventory.html).
 */
public class InventoryPage extends BasePage {

    private static final Logger log = LogManager.getLogger(InventoryPage.class);

    // -------------------------------------------------------------------------
    // Locators
    // -------------------------------------------------------------------------

    @FindBy(className = "title")
    private WebElement pageTitle;

    @FindBy(css = ".inventory_item")
    private List<WebElement> inventoryItems;

    @FindBy(css = ".inventory_item_name")
    private List<WebElement> itemNames;

    @FindBy(css = ".inventory_item_price")
    private List<WebElement> itemPrices;

    @FindBy(css = "[data-test='add-to-cart-sauce-labs-backpack']")
    private WebElement addBackpackToCartButton;

    @FindBy(css = "[data-test='add-to-cart-sauce-labs-bike-light']")
    private WebElement addBikeLightToCartButton;

    @FindBy(css = "[data-test='add-to-cart-sauce-labs-bolt-t-shirt']")
    private WebElement addBoltTShirtToCartButton;

    @FindBy(css = "[data-test='add-to-cart-sauce-labs-fleece-jacket']")
    private WebElement addFleeceJacketToCartButton;

    @FindBy(css = "[data-test='add-to-cart-sauce-labs-onesie']")
    private WebElement addOnesieToCartButton;

    @FindBy(css = "[data-test='add-to-cart-test.allthethings()-t-shirt-(red)']")
    private WebElement addRedTShirtToCartButton;

    @FindBy(css = ".shopping_cart_link")
    private WebElement cartIcon;

    @FindBy(css = ".shopping_cart_badge")
    private WebElement cartBadge;

    @FindBy(css = "[data-test='product-sort-container']")
    private WebElement sortDropdown;

    @FindBy(id = "react-burger-menu-btn")
    private WebElement burgerMenuButton;

    @FindBy(id = "logout_sidebar_link")
    private WebElement logoutLink;

    // -------------------------------------------------------------------------
    // Constructor
    // -------------------------------------------------------------------------

    public InventoryPage(WebDriver driver) {
        super(driver);
    }

    // -------------------------------------------------------------------------
    // Business-level actions
    // -------------------------------------------------------------------------

    public InventoryPage addBackpackToCart() {
        log.info("Adding Sauce Labs Backpack to cart");
        click(addBackpackToCartButton);
        return this;
    }

    public InventoryPage addBikeLightToCart() {
        log.info("Adding Sauce Labs Bike Light to cart");
        click(addBikeLightToCartButton);
        return this;
    }

    public InventoryPage addBoltTShirtToCart() {
        log.info("Adding Sauce Labs Bolt T-Shirt to cart");
        click(addBoltTShirtToCartButton);
        return this;
    }

    public InventoryPage addFleeceJacketToCart() {
        log.info("Adding Sauce Labs Fleece Jacket to cart");
        click(addFleeceJacketToCartButton);
        return this;
    }

    public CartPage goToCart() {
        log.info("Navigating to cart");
        click(cartIcon);
        return new CartPage(driver);
    }

    public InventoryPage sortBy(String sortOption) {
        log.info("Sorting products by: {}", sortOption);
        selectByVisibleText(sortDropdown, sortOption);
        return this;
    }

    public LoginPage logout() {
        log.info("Logging out");
        click(burgerMenuButton);
        waitUtil.waitForElementToBeClickable(logoutLink);
        click(logoutLink);
        return new LoginPage(driver);
    }

    // -------------------------------------------------------------------------
    // State queries
    // -------------------------------------------------------------------------

    public boolean isInventoryPageDisplayed() {
        return isDisplayed(pageTitle) && getText(pageTitle).equalsIgnoreCase("Products");
    }

    public String getPageHeading() {
        return getText(pageTitle);
    }

    public int getInventoryItemCount() {
        return inventoryItems.size();
    }

    public String getCartItemCount() {
        if (!isDisplayed(cartBadge)) return "0";
        return getText(cartBadge);
    }

    public List<String> getAllProductNames() {
        return itemNames.stream()
                .map(WebElement::getText)
                .collect(Collectors.toList());
    }

    public boolean isProductPresent(String productName) {
        return getAllProductNames().stream()
                .anyMatch(name -> name.equalsIgnoreCase(productName));
    }
}
