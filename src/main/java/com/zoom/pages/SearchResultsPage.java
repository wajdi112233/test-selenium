package com.zoom.pages;

import java.util.ArrayList;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class SearchResultsPage extends BasePage {

    private final By productCards = By.cssSelector(".product-miniature");
    private final By productNames = By.cssSelector(".product-miniature .product-name a");
    private final By heading = By.cssSelector("h1");

    public SearchResultsPage(WebDriver driver) {
        super(driver);
        wait.until(ExpectedConditions.presenceOfElementLocated(heading));
    }

    public String getHeading() {
        return textOf(visible(heading));
    }

    /** Attend que la page de résultats soit chargée (liste de produits ou message vide). */
    private void waitForResultsSettled() {
        wait.until(d -> !d.findElements(productCards).isEmpty()
                || pageText().contains("aucun produit")
                || pageText().contains("aucun résultat"));
    }

    public List<String> getProductTitles() {
        waitForResultsSettled();
        List<String> titles = new ArrayList<>();
        for (WebElement a : driver.findElements(productNames)) {
            titles.add(textOf(a));
        }
        return titles;
    }

    /** Compte immédiat (sans attente) : utile quand on s'attend à 0 résultat. */
    public int countProductsOrZero() {
        return driver.findElements(productCards).size();
    }

    public int countProducts() {
        waitForResultsSettled();
        return driver.findElements(productCards).size();
    }

    /** true si au moins un titre de produit contient le terme (insensible à la casse). */
    public boolean anyTitleContains(String term) {
        String t = term.toLowerCase();
        for (String title : getProductTitles()) {
            if (title.toLowerCase().contains(t)) {
                return true;
            }
        }
        return false;
    }

    public boolean showsNoResultMessage() {
        String text = pageText();
        return text.contains("aucun produit") || text.contains("aucun résultat")
                || text.contains("pas de résultat");
    }

    /** Ouvre le 1er produit portant la mention "En stock". */
    public ProductPage openFirstInStockProduct() {
        waitForResultsSettled();
        for (WebElement card : driver.findElements(productCards)) {
            List<WebElement> stock = card.findElements(By.cssSelector(".product-availability .available"));
            if (!stock.isEmpty() && textOf(stock.get(0)).equalsIgnoreCase("En stock")) {
                click(card.findElement(By.cssSelector(".product-name a")));
                return new ProductPage(driver);
            }
        }
        throw new IllegalStateException("Aucun produit 'En stock' trouvé dans les résultats");
    }

    /** Ouvre le 1er produit de la liste. */
    public ProductPage openFirstProduct() {
        waitForResultsSettled();
        List<WebElement> links = driver.findElements(productNames);
        if (links.isEmpty()) {
            throw new IllegalStateException("Aucun produit à ouvrir");
        }
        click(links.get(0));
        return new ProductPage(driver);
    }
}
