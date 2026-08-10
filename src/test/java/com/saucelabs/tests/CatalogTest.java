package com.saucelabs.tests;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.saucelabs.pages.InventoryPage;
import com.saucelabs.pages.ProductDetailPage;

public class CatalogTest extends BaseTest {

    @Test(description = "TC_CATALOG_001: Verify all catalog products are displayed with required details")
    public void testAllProductsDisplayedWithDetails() {
        InventoryPage inventoryPage = loginAsStandardUser();
        Assert.assertTrue(inventoryPage.getProductCount() > 0, "Catalog should list at least one product");
        Assert.assertTrue(inventoryPage.allProductsHaveDetails(),
                "Every product should display an image, name, description, and price");
    }

    @Test(description = "TC_CATALOG_002: Navigate to product detail page via product name")
    public void testNavigateToProductDetail() {
        InventoryPage inventoryPage = loginAsStandardUser();
        String productName = "Sauce Labs Backpack";

        ProductDetailPage detailPage = inventoryPage.clickProductName(productName);

        Assert.assertTrue(detailPage.isLoaded(), "User should be navigated to the product detail page");
        Assert.assertEquals(detailPage.getProductName(), productName);
        Assert.assertFalse(detailPage.getProductDescription().isEmpty(), "Description should be shown");
        Assert.assertFalse(detailPage.getProductPrice().isEmpty(), "Price should be shown");
    }
}
