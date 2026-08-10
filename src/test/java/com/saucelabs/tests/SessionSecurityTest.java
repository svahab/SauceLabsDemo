package com.saucelabs.tests;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.saucelabs.pages.InventoryPage;
import com.saucelabs.pages.LoginPage;

import utils.ConfigReader;
import utils.DataProvider;

public class SessionSecurityTest extends BaseTest {

    @Test(dataProvider = "unauthenticatedUrlData", dataProviderClass = DataProvider.class,
            description = "TC_LOGIN_022/TC_SESSION_006/TC_SESSION_007/TC_CATALOG_007: "
                    + "Direct URL access to protected pages without authentication")
    public void testDirectUrlAccessWithoutAuth(String relativePath, String expectedError) {
        driver.get(ConfigReader.getBaseUrl() + relativePath);
        LoginPage loginPage = new LoginPage(driver);
        Assert.assertTrue(loginPage.isErrorDisplayed(), "User should be blocked from the protected page");
        Assert.assertEquals(loginPage.getErrorMessage(), expectedError);
    }

    @Test(description = "TC_SESSION_001: Session terminates immediately upon logout")
    public void testSessionTerminatesAfterLogout() {
        InventoryPage inventoryPage = loginAsStandardUser();
        LoginPage loginPage = inventoryPage.logout();

        driver.get(ConfigReader.getBaseUrl() + "cart.html");
        Assert.assertTrue(loginPage.isErrorDisplayed(), "Protected pages should not be reachable after logout");
    }
}
