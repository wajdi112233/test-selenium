package com.zoom.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import com.zoom.utils.Config;

public class CartPage extends BasePage {

    private final By removeLinks = By.cssSelector("a.remove-from-cart");
    private final By lineNames = By.cssSelector(".product-line-grid .product-name a, .cart-item .product-name a");
    private final By subtotal = By.cssSelector("#cart-subtotal-products .value");
    private final By checkoutButton = By.cssSelector("a[href*='/commande']");

    public CartPage(WebDriver driver) {
        super(driver);
    }

    public CartPage open() {
        driver.get(Config.baseUrl() + "panier?action=show");
        wait.until(ExpectedConditions.urlContains("panier"));
        wait.until(d -> pageText().contains("panier"));
        return this;
    }

    public int countLines() {
        return driver.findElements(removeLinks).size();
    }

    public String getFirstLineName() {
        return textOf(driver.findElements(lineNames).get(0));
    }

    public String getSubtotalText() {
        return textOf(visible(subtotal));
    }

    public boolean isCheckoutButtonDisplayed() {
        return visibleOrNull(checkoutButton) != null;
    }

    public void removeFirstLine() {
        int before = countLines();
        WebElement remove = driver.findElements(removeLinks).get(0);
        click(remove);
        wait.until(d -> countLines() < before);
    }

    public boolean isEmpty() {
        return countLines() == 0
                && (pageText().contains("il n'y a plus d'articles dans votre panier")
                    || pageText().contains("il y a 0 article"));
    }
}
