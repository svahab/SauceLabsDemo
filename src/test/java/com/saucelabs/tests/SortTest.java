package com.saucelabs.tests;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.saucelabs.pages.InventoryPage;

import utils.DataProvider;

public class SortTest extends BaseTest {

    @Test(dataProvider = "sortOptionsData", dataProviderClass = DataProvider.class,
            description = "TC_SORT_003 covers 'Price (low to high)'; the other three sort options "
                    + "(high-to-low price, both name sorts) are not in the original spec.")
    public void testSortOptionReordersCorrectly(String sortLabel, String field, boolean ascending) {
        InventoryPage inventoryPage = loginAsStandardUser();

        inventoryPage.sortBy(sortLabel);

        if ("price".equals(field)) {
            List<Double> displayed = inventoryPage.getProductPricesInDisplayOrder();
            List<Double> expected = new ArrayList<>(displayed);
            Collections.sort(expected);
            if (!ascending) {
                Collections.reverse(expected);
            }
            Assert.assertEquals(displayed, expected, "Products should be ordered by " + sortLabel);
        } else {
            List<String> displayed = inventoryPage.getAllProductNames();
            List<String> expected = new ArrayList<>(displayed);
            Collections.sort(expected);
            if (!ascending) {
                Collections.reverse(expected);
            }
            Assert.assertEquals(displayed, expected, "Products should be ordered by " + sortLabel);
        }
    }
}
