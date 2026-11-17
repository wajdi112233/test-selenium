package com.zoom.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import com.zoom.utils.Config;

/** Page liste de produits d'une catégorie (ex. /914-pc-portables). */
public class CategoryPage extends BasePage {

    private final By heading = By.cssSelector("h1");
    private final By productCards = By.cssSelector(".product-miniature");
    private final By totalProducts = By.cssSelector(".total-products");

    public CategoryPage(WebDriver driver) {
        super(driver);
    }

    public CategoryPage open(String path) {
        driver.get(Config.baseUrl() + path.replaceAll("^/+", ""));
        wait.until(ExpectedConditions.presenceOfElementLocated(heading));
        return this;
    }

    public String getHeading() {
        return textOf(visible(heading));
    }

    public int countProducts() {
        wait.until(d -> !d.findElements(productCards).isEmpty());
        return driver.findElements(productCards).size();
    }

    public String getTotalProductsText() {
        WebElement e = visibleOrNull(totalProducts);
        return e == null ? "" : textOf(e);
    }

    public boolean hasPage(int number) {
        return isPresent(By.cssSelector("a.js-search-link[href*='page=" + number + "']"));
    }

    public void goToPage(int number) {
        WebElement link = driver.findElements(
                By.cssSelector("a.js-search-link[href*='page=" + number + "']")).get(0);
        click(link);
        wait.until(ExpectedConditions.urlContains("page=" + number));
    }
}
