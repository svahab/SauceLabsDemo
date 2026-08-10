package com.saucelabs.pages;

import java.util.ArrayList;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

public class CheckoutOverviewPage extends BasePage {

    @FindBy(className = "cart_item")
    private List<WebElement> overviewItems;

    @FindBy(className = "summary_subtotal_label")
    private WebElement subtotalLabel;

    @FindBy(className = "summary_tax_label")
    private WebElement taxLabel;

    @FindBy(className = "summary_total_label")
    private WebElement totalLabel;

    @FindBy(id = "finish")
    private WebElement finishButton;

    @FindBy(id = "cancel")
    private WebElement cancelButton;

    public CheckoutOverviewPage(WebDriver driver) {
        super(driver);
    }

    public boolean isLoaded() {
        return getCurrentUrl().contains("checkout-step-two.html");
    }

    public int getItemCount() {
        return overviewItems.size();
    }

    public List<String> getItemNames() {
        List<String> names = new ArrayList<>();
        for (WebElement item : overviewItems) {
            names.add(item.findElement(By.className("inventory_item_name")).getText());
        }
        return names;
    }

    public double getSubtotal() {
        return parseAmount(subtotalLabel.getText());
    }

    public double getTax() {
        return parseAmount(taxLabel.getText());
    }

    public double getTotal() {
        return parseAmount(totalLabel.getText());
    }

    public CheckoutCompletePage clickFinish() {
        finishButton.click();
        return new CheckoutCompletePage(driver);
    }

    public InventoryPage cancel() {
        cancelButton.click();
        return new InventoryPage(driver);
    }

    /** Labels read e.g. "Item total: $39.98" / "Tax: $3.20" / "Total: $43.18". */
    private double parseAmount(String labelText) {
        String numeric = labelText.replaceAll("[^0-9.]", "");
        return Double.parseDouble(numeric);
    }
}
