package com.zoom.pages;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import com.zoom.utils.Config;

public class HomePage extends BasePage {

    private final By searchInput = By.cssSelector("form[action*='recherche'] input[name='s']");
    private final By searchButton = By.cssSelector("form[action*='recherche'] button[type='submit']");
    private final By logoLink = By.cssSelector("a:has(img[src*='logo'])");
    private final By loginLink = By.cssSelector("a[href*='connexion']");
    private final By cartLink = By.cssSelector("a.cart-link");
    private final By productCards = By.cssSelector(".product-miniature");
    private final By footerLinks = By.cssSelector("footer a[href*='/content/']");

    public HomePage(WebDriver driver) {
        super(driver);
    }

    public HomePage open() {
        driver.get(Config.baseUrl());
        wait.until(ExpectedConditions.presenceOfElementLocated(searchInput));
        return this;
    }

    public boolean isSearchBarDisplayed() {
        return visibleOrNull(searchInput) != null;
    }

    public boolean isLogoLinkingToHome() {
        List<WebElement> logos = driver.findElements(logoLink);
        for (WebElement l : logos) {
            String href = l.getAttribute("href");
            if (href != null && href.replaceAll("/+$", "").equals(Config.baseUrl().replaceAll("/+$", ""))) {
                return true;
            }
        }
        return false;
    }

    public boolean hasLoginLink() {
        return isPresent(loginLink);
    }

    public boolean hasCartLink() {
        return isPresent(cartLink);
    }

    public int countFooterInfoLinks() {
        return driver.findElements(footerLinks).size();
    }

    /** Lance une recherche avec la touche Entrée. */
    public SearchResultsPage search(String term) {
        WebElement input = visible(searchInput);
        input.clear();
        input.sendKeys(term);
        input.sendKeys(Keys.ENTER);
        wait.until(ExpectedConditions.urlContains("recherche"));
        return new SearchResultsPage(driver);
    }

    /** Lance une recherche en cliquant sur le bouton loupe. */
    public SearchResultsPage searchWithButton(String term) {
        WebElement input = visible(searchInput);
        input.clear();
        input.sendKeys(term);
        click(visible(searchButton));
        wait.until(ExpectedConditions.urlContains("recherche"));
        return new SearchResultsPage(driver);
    }

    public int countProductCards() {
        return driver.findElements(productCards).size();
    }

    /** true si le menu contient un lien dont l'URL contient le fragment (ex. /695-informatique). */
    public boolean menuHasCategory(String urlFragment) {
        return isPresent(By.cssSelector("a[href*='" + urlFragment + "']"));
    }

    /** Clique sur le lien de catégorie du menu (clic JS : le méga-menu est un survol). */
    public CategoryPage openCategoryFromMenu(String urlFragment) {
        WebElement link = driver.findElements(By.cssSelector("a[href*='" + urlFragment + "']")).get(0);
        ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("arguments[0].click();", link);
        wait.until(ExpectedConditions.urlContains(urlFragment));
        return new CategoryPage(driver);
    }
}
