package com.zoom.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

public class ProductPage extends BasePage {

    private final By title = By.cssSelector("h1.page-heading, h1");
    private final By price = By.cssSelector(".current-price .price, .product-price");
    private final By availability = By.cssSelector("#product-availability");
    private final By addToCart = By.cssSelector("button[data-button-action='add-to-cart']");
    private final By quantity = By.cssSelector("#quantity_wanted");

    public ProductPage(WebDriver driver) {
        super(driver);
        visible(title);
    }

    public String getTitleText() {
        return textOf(visible(title));
    }

    public boolean isTitleDisplayed() {
        return visibleOrNull(title) != null;
    }

    public String getPriceText() {
        return textOf(visible(price));
    }

    public String getAvailabilityText() {
        return textOf(visible(availability));
    }

    public boolean isAddToCartEnabled() {
        WebElement b = visible(addToCart);
        return b.isEnabled();
    }

    public String getQuantityValue() {
        return visible(quantity).getAttribute("value");
    }

    /** Ajoute au panier puis attend que le compteur de l'en-tête augmente. */
    public void addToCart() {
        int before = getCartCount();
        click(visible(addToCart));
        wait.until(d -> getCartCount() > before);
    }
}
