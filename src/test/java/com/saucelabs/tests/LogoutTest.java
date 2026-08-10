package com.saucelabs.tests;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.saucelabs.pages.InventoryPage;
import com.saucelabs.pages.LoginPage;

import utils.ConfigReader;

public class LogoutTest extends BaseTest {

    @Test(description = "TC_LOGOUT_001: Successful logout via hamburger menu")
    public void testSuccessfulLogout() {
        InventoryPage inventoryPage = loginAsStandardUser();

        inventoryPage.logout();

        Assert.assertEquals(driver.getCurrentUrl(), ConfigReader.getBaseUrl(),
                "User should be redirected to the login page");
    }

    @Test(description = "TC_LOGOUT_002: Verify cart/session data is inaccessible after logout")
    public void testCartDataInaccessibleAfterLogout() {
        InventoryPage inventoryPage = loginAsStandardUser();
        inventoryPage.addProductToCart("Sauce Labs Backpack");

        LoginPage loginPage = inventoryPage.logout();

        driver.get(ConfigReader.getBaseUrl() + "cart.html");
        Assert.assertTrue(loginPage.isErrorDisplayed(), "Cart page should not be accessible after logout");
    }

    @Test(description = "TC_LOGOUT_004: Re-login immediately after logout")
    public void testReloginAfterLogout() {
        InventoryPage inventoryPage = loginAsStandardUser();

        LoginPage loginPage = inventoryPage.logout();
        InventoryPage reloggedInPage = loginPage.login(STANDARD_USER, PASSWORD);

        Assert.assertTrue(reloggedInPage.isLoaded(), "User should log back in and be redirected to the catalog page");
    }
}
