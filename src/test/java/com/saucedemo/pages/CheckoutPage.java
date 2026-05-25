package com.saucedemo.pages;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

/**
 * CheckoutPage — covers checkout step 1 (info), step 2 (overview), and order confirmation.
 *
 * Using a single page object for the multi-step checkout flow keeps navigation chains readable:
 *   cartPage.proceedToCheckout()
 *           .enterDetails("First", "Last", "12345")
 *           .confirm()
 *           .isOrderComplete()
 */
public class CheckoutPage extends BasePage {

    private static final Logger log = LogManager.getLogger(CheckoutPage.class);

    // -------------------------------------------------------------------------
    // Step 1 — Customer Information
    // -------------------------------------------------------------------------

    @FindBy(id = "first-name")
    private WebElement firstNameField;

    @FindBy(id = "last-name")
    private WebElement lastNameField;

    @FindBy(id = "postal-code")
    private WebElement postalCodeField;

    @FindBy(id = "continue")
    private WebElement continueButton;

    @FindBy(css = "[data-test='error']")
    private WebElement checkoutErrorMessage;

    // -------------------------------------------------------------------------
    // Step 2 — Checkout Overview
    // -------------------------------------------------------------------------

    @FindBy(className = "title")
    private WebElement pageTitle;

    @FindBy(css = ".cart_item")
    private java.util.List<WebElement> overviewItems;

    @FindBy(css = ".summary_total_label")
    private WebElement totalLabel;

    @FindBy(css = ".summary_tax_label")
    private WebElement taxLabel;

    @FindBy(id = "finish")
    private WebElement finishButton;

    @FindBy(id = "cancel")
    private WebElement cancelButton;

    // -------------------------------------------------------------------------
    // Confirmation Page
    // -------------------------------------------------------------------------

    @FindBy(css = ".complete-header")
    private WebElement confirmationHeader;

    @FindBy(css = ".complete-text")
    private WebElement confirmationText;

    @FindBy(id = "back-to-products")
    private WebElement backToProductsButton;

    // -------------------------------------------------------------------------
    // Constructor
    // -------------------------------------------------------------------------

    public CheckoutPage(WebDriver driver) {
        super(driver);
    }

    // -------------------------------------------------------------------------
    // Business-level actions
    // -------------------------------------------------------------------------

    /**
     * Fills in checkout information form and advances to the overview.
     */
    public CheckoutPage enterShippingDetails(String firstName, String lastName, String postalCode) {
        log.info("Entering shipping details: {} {}, {}", firstName, lastName, postalCode);
        type(firstNameField, firstName);
        type(lastNameField, lastName);
        type(postalCodeField, postalCode);
        click(continueButton);
        return this;
    }

    /**
     * Confirms the order on the overview screen.
     */
    public CheckoutPage finishCheckout() {
        log.info("Finishing checkout — clicking Finish");
        click(finishButton);
        return this;
    }

    public InventoryPage backToProducts() {
        log.info("Navigating back to products from confirmation screen");
        click(backToProductsButton);
        return new InventoryPage(driver);
    }

    public CheckoutPage cancel() {
        log.info("Cancelling checkout");
        click(cancelButton);
        return this;
    }

    // -------------------------------------------------------------------------
    // State queries
    // -------------------------------------------------------------------------

    public boolean isCheckoutStep1Displayed() {
        return isDisplayed(firstNameField);
    }

    public boolean isCheckoutStep2Displayed() {
        return isDisplayed(finishButton) && getText(pageTitle).equalsIgnoreCase("Checkout: Overview");
    }

    public boolean isOrderComplete() {
        return isDisplayed(confirmationHeader) &&
               getText(confirmationHeader).equalsIgnoreCase("Thank you for your order!");
    }

    public String getConfirmationHeader() {
        return getText(confirmationHeader);
    }

    public String getConfirmationText() {
        return getText(confirmationText);
    }

    public String getOrderTotal() {
        return getText(totalLabel);
    }

    public String getCheckoutErrorMessage() {
        return getText(checkoutErrorMessage);
    }

    public boolean isCheckoutErrorDisplayed() {
        return isDisplayed(checkoutErrorMessage);
    }

    public int getOverviewItemCount() {
        return overviewItems.size();
    }
}
