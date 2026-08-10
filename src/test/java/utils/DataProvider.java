package utils;

/**
 * Named "DataProvider" per the framework spec, which collides with
 * org.testng.annotations.DataProvider if that annotation is imported in this
 * file. To avoid the collision, the annotation is referenced fully-qualified
 * below instead of imported. Consumers only need "import utils.DataProvider;"
 * and reference methods via @Test(dataProvider = "...", dataProviderClass = DataProvider.class).
 */
public class DataProvider {

    @org.testng.annotations.DataProvider(name = "invalidLoginData")
    public static Object[][] invalidLoginData() {
        return new Object[][] {
                // username, password, expectedError
                { "locked_out_user", "secret_sauce", "Epic sadface: Sorry, this user has been locked out." },
                { "random_user123", "secret_sauce",
                        "Epic sadface: Username and password do not match any user in this service" },
                { "standard_user", "wrongPass1",
                        "Epic sadface: Username and password do not match any user in this service" },
                { "", "", "Epic sadface: Username is required" },
                { "' OR '1'='1", "' OR '1'='1",
                        "Epic sadface: Username and password do not match any user in this service" }
        };
    }

    @org.testng.annotations.DataProvider(name = "unauthenticatedUrlData")
    public static Object[][] unauthenticatedUrlData() {
        return new Object[][] {
                // relative path, expected error message
                { "inventory.html", "Epic sadface: You can only access '/inventory.html' when you are logged in." },
                { "cart.html", "Epic sadface: You can only access '/cart.html' when you are logged in." },
                { "checkout-step-one.html",
                        "Epic sadface: You can only access '/checkout-step-one.html' when you are logged in." }
        };
    }

    @org.testng.annotations.DataProvider(name = "checkoutMandatoryFieldData")
    public static Object[][] checkoutMandatoryFieldData() {
        return new Object[][] {
                // firstName, lastName, zip, expectedError
                { "", "Doe", "12345", "Error: First Name is required" },
                { "John", "", "12345", "Error: Last Name is required" },
                { "John", "Doe", "", "Error: Postal Code is required" }
        };
    }

    @org.testng.annotations.DataProvider(name = "sortOptionsData")
    public static Object[][] sortOptionsData() {
        return new Object[][] {
                // sort dropdown label, field to compare ("price" or "name"), ascending
                { "Price (low to high)", "price", true },
                { "Price (high to low)", "price", false },
                { "Name (A to Z)", "name", true },
                { "Name (Z to A)", "name", false }
        };
    }
}
