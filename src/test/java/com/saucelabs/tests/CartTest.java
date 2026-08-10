package com.saucelabs.tests;

import java.util.List;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.saucelabs.pages.CartPage;
import com.saucelabs.pages.InventoryPage;
import com.saucelabs.pages.ProductDetailPage;

public class CartTest extends BaseTest {

    @Test(description = "TC_CART_001: Add a single product to the cart from the catalog page")
    public void testAddSingleProductToCart() {
        InventoryPage inventoryPage = loginAsStandardUser();
        String product = "Sauce Labs Backpack";

        inventoryPage.addProductToCart(product);

        Assert.assertTrue(inventoryPage.isRemoveButtonDisplayed(product), "Button should change to 'Remove'");
        Assert.assertEquals(inventoryPage.getCartBadgeCount(), 1, "Cart badge should show 1");
    }

    @Test(description = "TC_CART_002: Add multiple different products to the cart")
    public void testAddMultipleProductsToCart() {
        InventoryPage inventoryPage = loginAsStandardUser();
        String[] products = { "Sauce Labs Backpack", "Sauce Labs Bike Light", "Sauce Labs Fleece Jacket" };

        for (String product : products) {
            inventoryPage.addProductToCart(product);
        }

        Assert.assertEquals(inventoryPage.getCartBadgeCount(), 3, "Cart badge should show 3");
        for (String product : products) {
            Assert.assertTrue(inventoryPage.isRemoveButtonDisplayed(product),
                    "Button for " + product + " should change to 'Remove'");
        }
    }

    @Test(description = "TC_CART_003: Remove a product from the cart via the catalog page")
    public void testRemoveProductFromCatalogPage() {
        InventoryPage inventoryPage = loginAsStandardUser();
        String product = "Sauce Labs Backpack";
        inventoryPage.addProductToCart(product);

        inventoryPage.removeProductFromCart(product);

        Assert.assertFalse(inventoryPage.isRemoveButtonDisplayed(product), "Button should revert to 'Add to cart'");
        Assert.assertEquals(inventoryPage.getCartBadgeCount(), 0, "Cart badge should decrease to 0");
    }

    @Test(description = "TC_CART_004: Remove a product from the Cart page")
    public void testRemoveProductFromCartPage() {
        InventoryPage inventoryPage = loginAsStandardUser();
        String product = "Sauce Labs Onesie";
        inventoryPage.addProductToCart(product);

        CartPage cartPage = inventoryPage.openCart();
        cartPage.removeItem(product);

        Assert.assertEquals(cartPage.getItemCount(), 0, "Item should be removed from the cart list");
        Assert.assertEquals(cartPage.getCartBadgeCount(), 0, "Cart badge should update/disappear");
    }

    @Test(description = "TC_CART_005: Cart badge count accuracy across add/remove actions")
    public void testCartBadgeAccuracyAcrossAddRemove() {
        InventoryPage inventoryPage = loginAsStandardUser();

        inventoryPage.addProductToCart("Sauce Labs Backpack");
        inventoryPage.addProductToCart("Sauce Labs Bike Light");
        inventoryPage.removeProductFromCart("Sauce Labs Backpack");

        Assert.assertEquals(inventoryPage.getCartBadgeCount(), 1,
                "Cart badge should correctly display 1 after the add/remove sequence");
    }

    @Test(description = "TC_CART_008: Cart contents persist across page navigation")
    public void testCartPersistsAcrossNavigation() {
        InventoryPage inventoryPage = loginAsStandardUser();
        String product1 = "Sauce Labs Backpack";
        String product2 = "Sauce Labs Bike Light";
        inventoryPage.addProductToCart(product1);
        inventoryPage.addProductToCart(product2);

        ProductDetailPage detailPage = inventoryPage.clickProductName("Sauce Labs Bolt T-Shirt");
        InventoryPage backToInventory = detailPage.goBack();

        CartPage cartPage = backToInventory.openCart();
        List<String> cartItemNames = cartPage.getCartItemNames();
        Assert.assertEquals(cartPage.getItemCount(), 2, "Cart should still show the 2 previously added items");
        Assert.assertTrue(cartItemNames.contains(product1) && cartItemNames.contains(product2),
                "Cart should contain both previously added items");
    }

    @Test(description = "TC_CART_012: Checkout button navigates to checkout with items present")
    public void testCheckoutButtonNavigatesWithItemsPresent() {
        InventoryPage inventoryPage = loginAsStandardUser();
        inventoryPage.addProductToCart("Sauce Labs Backpack");

        CartPage cartPage = inventoryPage.openCart();

        Assert.assertTrue(cartPage.clickCheckout().isLoaded(),
                "User should be navigated to the 'Checkout: Your Information' page");
    }

    @Test(description = "Continue Shopping button on the Cart page returns to the catalog with cart contents intact "
            + "(not in the original spec; CartPage.clickContinueShopping() existed but was never exercised)")
    public void testContinueShoppingReturnsToCatalog() {
        InventoryPage inventoryPage = loginAsStandardUser();
        inventoryPage.addProductToCart("Sauce Labs Backpack");

        CartPage cartPage = inventoryPage.openCart();
        InventoryPage backToInventory = cartPage.clickContinueShopping();

        Assert.assertTrue(backToInventory.isLoaded(), "Continue Shopping should return to the Product Catalog page");
        Assert.assertEquals(backToInventory.getCartBadgeCount(), 1,
                "Cart contents should be unaffected by Continue Shopping");
    }
}
