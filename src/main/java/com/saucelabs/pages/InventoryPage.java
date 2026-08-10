package com.saucelabs.pages;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.Select;

public class InventoryPage extends BasePage {

    @FindBy(className = "inventory_item")
    private List<WebElement> inventoryItems;

    @FindBy(className = "product_sort_container")
    private WebElement sortDropdown;

    public InventoryPage(WebDriver driver) {
        super(driver);
    }

    public boolean isLoaded() {
        return getCurrentUrl().contains("inventory.html");
    }

    public int getProductCount() {
        return inventoryItems.size();
    }

    public List<String> getAllProductNames() {
        List<String> names = new ArrayList<>();
        for (WebElement item : inventoryItems) {
            names.add(item.findElement(By.className("inventory_item_name")).getText());
        }
        return names;
    }

    public boolean allProductsHaveDetails() {
        for (WebElement item : inventoryItems) {
            boolean hasImage = !item.findElements(By.tagName("img")).isEmpty();
            boolean hasName = !item.findElements(By.className("inventory_item_name")).isEmpty();
            boolean hasDescription = !item.findElements(By.className("inventory_item_desc")).isEmpty();
            boolean hasPrice = !item.findElements(By.className("inventory_item_price")).isEmpty();
            if (!(hasImage && hasName && hasDescription && hasPrice)) {
                return false;
            }
        }
        return true;
    }

    public void addProductToCart(String productName) {
        findItemByName(productName).findElement(By.tagName("button")).click();
    }

    public void removeProductFromCart(String productName) {
        findItemByName(productName).findElement(By.tagName("button")).click();
    }

    public boolean isRemoveButtonDisplayed(String productName) {
        String buttonText = findItemByName(productName).findElement(By.tagName("button")).getText();
        return "Remove".equalsIgnoreCase(buttonText);
    }

    public ProductDetailPage clickProductName(String productName) {
        WebElement nameElement = findItemByName(productName).findElement(By.className("inventory_item_name"));
        nameElement.click();
        return new ProductDetailPage(driver);
    }

    public void sortBy(String visibleText) {
        new Select(sortDropdown).selectByVisibleText(visibleText);
    }

    public List<Double> getProductPricesInDisplayOrder() {
        List<Double> prices = new ArrayList<>();
        List<WebElement> priceElements = driver.findElements(By.className("inventory_item_price"));
        for (WebElement priceElement : priceElements) {
            prices.add(parsePrice(priceElement.getText()));
        }
        return prices;
    }

    private WebElement findItemByName(String productName) {
        for (WebElement item : inventoryItems) {
            String name = item.findElement(By.className("inventory_item_name")).getText();
            if (name.equalsIgnoreCase(productName)) {
                return item;
            }
        }
        throw new NoSuchElementException("Product not found in catalog: " + productName);
    }

    private double parsePrice(String priceText) {
        return Double.parseDouble(priceText.replace("$", "").trim());
    }
}
