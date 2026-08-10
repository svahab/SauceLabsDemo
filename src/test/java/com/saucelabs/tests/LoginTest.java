package com.saucelabs.tests;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.saucelabs.pages.InventoryPage;
import com.saucelabs.pages.LoginPage;

import utils.DataProvider;

public class LoginTest extends BaseTest {

    @Test(description = "TC_LOGIN_001: Valid login with standard_user")
    public void testValidLoginStandardUser() {
        LoginPage loginPage = new LoginPage(driver);
        InventoryPage inventoryPage = loginPage.login(STANDARD_USER, PASSWORD);
        Assert.assertTrue(inventoryPage.isLoaded(), "User should be redirected to the Product Catalog page");
    }

    @Test(dataProvider = "invalidLoginData", dataProviderClass = DataProvider.class,
            description = "TC_LOGIN_002/007/008/009/013: Invalid login scenarios "
                    + "(locked-out user, unregistered user, wrong password, blank fields, SQL injection)")
    public void testInvalidLoginScenarios(String username, String password, String expectedError) {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.login(username, password);
        Assert.assertTrue(loginPage.isErrorDisplayed(), "An error message should be displayed");
        Assert.assertEquals(loginPage.getErrorMessage(), expectedError);
    }
}
