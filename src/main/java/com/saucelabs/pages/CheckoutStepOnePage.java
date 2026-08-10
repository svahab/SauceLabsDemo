package com.saucelabs.pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class CheckoutStepOnePage extends BasePage {

    @FindBy(id = "first-name")
    private WebElement firstNameInput;

    @FindBy(id = "last-name")
    private WebElement lastNameInput;

    @FindBy(id = "postal-code")
    private WebElement postalCodeInput;

    @FindBy(id = "continue")
    private WebElement continueButton;

    @FindBy(id = "cancel")
    private WebElement cancelButton;

    @FindBy(css = "[data-test='error']")
    private WebElement errorMessage;

    public CheckoutStepOnePage(WebDriver driver) {
        super(driver);
    }

    public boolean isLoaded() {
        return getCurrentUrl().contains("checkout-step-one.html");
    }

    public void enterCustomerInfo(String firstName, String lastName, String zip) {
        if (firstName != null && !firstName.isEmpty()) {
            firstNameInput.sendKeys(firstName);
        }
        if (lastName != null && !lastName.isEmpty()) {
            lastNameInput.sendKeys(lastName);
        }
        if (zip != null && !zip.isEmpty()) {
            postalCodeInput.sendKeys(zip);
        }
    }

    public void clickContinue() {
        continueButton.click();
    }

    /** Happy-path helper: fills every field and continues on to the Overview page. */
    public CheckoutOverviewPage continueToOverview(String firstName, String lastName, String zip) {
        enterCustomerInfo(firstName, lastName, zip);
        clickContinue();
        return new CheckoutOverviewPage(driver);
    }

    /** Cancel on this step returns to the Cart page, not the catalog (verified live). */
    public CartPage cancel() {
        cancelButton.click();
        return new CartPage(driver);
    }

    public String getErrorMessage() {
        wait.until(ExpectedConditions.visibilityOf(errorMessage));
        return errorMessage.getText();
    }
}
