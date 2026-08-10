package com.saucelabs.tests;

import java.util.List;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.saucelabs.pages.CartPage;
import com.saucelabs.pages.CheckoutCompletePage;
import com.saucelabs.pages.CheckoutOverviewPage;
import com.saucelabs.pages.CheckoutStepOnePage;
import com.saucelabs.pages.InventoryPage;

import utils.DataProvider;

public class CheckoutTest extends BaseTest {

    private CheckoutStepOnePage addItemsAndGoToCheckout(String... products) {
        InventoryPage inventoryPage = loginAsStandardUser();
        for (String product : products) {
            inventoryPage.addProductToCart(product);
        }
        CartPage cartPage = inventoryPage.openCart();
        return cartPage.clickCheckout();
    }

    @Test(description = "TC_CHECKOUT_001: Complete Customer Information step with valid data")
    public void testValidCustomerInformation() {
        CheckoutStepOnePage checkoutStepOne = addItemsAndGoToCheckout("Sauce Labs Backpack");

        CheckoutOverviewPage overviewPage = checkoutStepOne.continueToOverview("John", "Doe", "12345");

        Assert.assertTrue(overviewPage.isLoaded(), "User should proceed to the 'Checkout: Overview' page");
    }

    @Test(dataProvider = "checkoutMandatoryFieldData", dataProviderClass = DataProvider.class,
            description = "TC_CHECKOUT_002/003/004: Mandatory field validation on the Customer Information step")
    public void testMandatoryFieldValidation(String firstName, String lastName, String zip, String expectedError) {
        CheckoutStepOnePage checkoutStepOne = addItemsAndGoToCheckout("Sauce Labs Backpack");

        checkoutStepOne.enterCustomerInfo(firstName, lastName, zip);
        checkoutStepOne.clickContinue();

        Assert.assertEquals(checkoutStepOne.getErrorMessage(), expectedError);
    }

    @Test(description = "TC_CHECKOUT_014: Order Overview displays correct item list and quantities")
    public void testOverviewDisplaysCorrectItems() {
        CheckoutStepOnePage checkoutStepOne = addItemsAndGoToCheckout("Sauce Labs Backpack", "Sauce Labs Bike Light");

        CheckoutOverviewPage overviewPage = checkoutStepOne.continueToOverview("John", "Doe", "12345");

        List<String> itemNames = overviewPage.getItemNames();
        Assert.assertEquals(overviewPage.getItemCount(), 2, "Overview should list both items");
        Assert.assertTrue(itemNames.contains("Sauce Labs Backpack"));
        Assert.assertTrue(itemNames.contains("Sauce Labs Bike Light"));
    }

    @Test(description = "TC_CHECKOUT_015: Order Overview item subtotal and tax calculation accuracy")
    public void testSubtotalAndTaxCalculationAccuracy() {
        CheckoutStepOnePage checkoutStepOne = addItemsAndGoToCheckout("Sauce Labs Backpack", "Sauce Labs Bike Light");

        CheckoutOverviewPage overviewPage = checkoutStepOne.continueToOverview("John", "Doe", "12345");

        double expectedSubtotal = 29.99 + 9.99;
        Assert.assertEquals(overviewPage.getSubtotal(), expectedSubtotal, 0.001, "Subtotal should equal $39.98");

        double expectedTotal = Math.round((overviewPage.getSubtotal() + overviewPage.getTax()) * 100.0) / 100.0;
        Assert.assertEquals(overviewPage.getTotal(), expectedTotal, 0.01, "Total should equal subtotal plus tax");
    }

    @Test(description = "TC_CHECKOUT_017: Finish button completes the order and shows confirmation")
    public void testFinishOrderShowsConfirmation() {
        CheckoutStepOnePage checkoutStepOne = addItemsAndGoToCheckout("Sauce Labs Backpack");
        CheckoutOverviewPage overviewPage = checkoutStepOne.continueToOverview("John", "Doe", "12345");

        CheckoutCompletePage completePage = overviewPage.clickFinish();

        Assert.assertTrue(completePage.isLoaded(), "User should reach the order confirmation page");
        Assert.assertEquals(completePage.getConfirmationMessage(), "Thank you for your order!");
    }

    @Test(description = "TC_CHECKOUT_022: Cart is emptied after successful order completion")
    public void testCartEmptiedAfterOrderCompletion() {
        CheckoutStepOnePage checkoutStepOne = addItemsAndGoToCheckout("Sauce Labs Backpack", "Sauce Labs Bike Light");
        CheckoutOverviewPage overviewPage = checkoutStepOne.continueToOverview("John", "Doe", "12345");

        CheckoutCompletePage completePage = overviewPage.clickFinish();

        Assert.assertTrue(completePage.isLoaded());
        Assert.assertEquals(completePage.getCartBadgeCount(), 0,
                "Cart icon should show no badge/count after order completion");
    }

    @Test(description = "Cancel on the Customer Information step returns to the Cart page, not the catalog "
            + "(not in the original spec; CheckoutStepOnePage.cancel() existed but was never exercised — it had "
            + "the wrong return type, InventoryPage instead of CartPage, until this test caught it)")
    public void testCancelOnCustomerInformationReturnsToCart() {
        InventoryPage inventoryPage = loginAsStandardUser();
        inventoryPage.addProductToCart("Sauce Labs Backpack");
        CartPage cartPage = inventoryPage.openCart();
        CheckoutStepOnePage checkoutStepOne = cartPage.clickCheckout();

        CartPage backToCart = checkoutStepOne.cancel();

        Assert.assertTrue(backToCart.isLoaded(), "Cancel should return to the Cart page");
        Assert.assertEquals(backToCart.getItemCount(), 1, "Cart contents should be unaffected by Cancel");
    }

    @Test(description = "Cancel on the Order Overview step returns to the Product Catalog page "
            + "(not in the original spec; CheckoutOverviewPage.cancel() existed but was never exercised)")
    public void testCancelOnOverviewReturnsToCatalog() {
        CheckoutStepOnePage checkoutStepOne = addItemsAndGoToCheckout("Sauce Labs Backpack");
        CheckoutOverviewPage overviewPage = checkoutStepOne.continueToOverview("John", "Doe", "12345");

        InventoryPage inventoryPage = overviewPage.cancel();

        Assert.assertTrue(inventoryPage.isLoaded(), "Cancel should return to the Product Catalog page");
    }

    @Test(description = "Back Home on the order confirmation page returns to the Product Catalog page "
            + "(not in the original spec; CheckoutCompletePage.backToProducts() existed but was never exercised)")
    public void testBackToProductsAfterOrderCompletion() {
        CheckoutStepOnePage checkoutStepOne = addItemsAndGoToCheckout("Sauce Labs Backpack");
        CheckoutOverviewPage overviewPage = checkoutStepOne.continueToOverview("John", "Doe", "12345");
        CheckoutCompletePage completePage = overviewPage.clickFinish();

        InventoryPage inventoryPage = completePage.backToProducts();

        Assert.assertTrue(inventoryPage.isLoaded(), "Back Home should return to the Product Catalog page");
        Assert.assertEquals(inventoryPage.getCartBadgeCount(), 0, "Cart should remain empty after returning to the catalog");
    }
}
