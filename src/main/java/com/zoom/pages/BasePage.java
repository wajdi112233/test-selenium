package com.zoom.pages;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.zoom.utils.Config;

/**
 * Socle des Page Objects. Le site contient des doublons desktop/mobile
 * (ex. 3 champs de recherche) : on travaille donc toujours sur le premier
 * élément AFFICHÉ.
 */
public abstract class BasePage {

    protected final WebDriver driver;
    protected final WebDriverWait wait;
    protected final WebDriverWait shortWait;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(Config.getInt("explicit.wait")));
        this.shortWait = new WebDriverWait(driver, Duration.ofSeconds(4));
    }

    /** Premier élément affiché correspondant au locator (attend jusqu'à explicit.wait). */
    protected WebElement visible(By by) {
        return wait.until(d -> firstDisplayed(d.findElements(by)));
    }

    /** Comme visible() mais retourne null (sans exception) après quelques secondes. */
    protected WebElement visibleOrNull(By by) {
        try {
            return shortWait.until(d -> firstDisplayed(d.findElements(by)));
        } catch (TimeoutException e) {
            return null;
        }
    }

    private static WebElement firstDisplayed(List<WebElement> elements) {
        for (WebElement e : elements) {
            try {
                if (e.isDisplayed()) {
                    return e;
                }
            } catch (RuntimeException ignored) {
                // élément devenu obsolète : on continue
            }
        }
        return null;
    }

    protected boolean isPresent(By by) {
        return !driver.findElements(by).isEmpty();
    }

    /** Clic natif, avec repli JavaScript si l'élément est masqué ou recouvert. */
    protected void click(WebElement element) {
        try {
            ((JavascriptExecutor) driver).executeScript(
                    "arguments[0].scrollIntoView({block:'center'});", element);
            element.click();
        } catch (RuntimeException e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
        }
    }

    protected String textOf(WebElement element) {
        Object t = ((JavascriptExecutor) driver).executeScript(
                "return arguments[0].textContent;", element);
        return t == null ? "" : t.toString().replaceAll("\\s+", " ").trim();
    }

    public String getTitle() {
        return driver.getTitle();
    }

    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }

    /** Texte complet de la page, en minuscules (pour les vérifications de messages). */
    public String pageText() {
        Object t = ((JavascriptExecutor) driver).executeScript(
                "return document.body.textContent;");
        return t == null ? "" : t.toString().replaceAll("\\s+", " ").toLowerCase();
    }

    /** Compteur du panier dans l'en-tête (0 si absent). */
    public int getCartCount() {
        List<WebElement> counters = driver.findElements(By.cssSelector(".cart-products-count"));
        for (WebElement c : counters) {
            String t = textOf(c).replaceAll("[^0-9]", "");
            if (!t.isEmpty()) {
                return Integer.parseInt(t);
            }
        }
        return 0;
    }

    public void waitCartCountEquals(int expected) {
        wait.until(d -> getCartCount() == expected);
    }
}
