package com.zoom.pages;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import com.zoom.utils.Config;

public class LoginPage extends BasePage {

    private final By form = By.cssSelector("#login-form");
    private final By email = By.cssSelector("#login-form input[name='email']");
    private final By password = By.cssSelector("#login-form input[name='password']");
    private final By submit = By.cssSelector("#submit-login");
    private final By forgotLink = By.cssSelector("a[href*='recuperation-mot-de-passe']");
    private final By createAccountLink = By.cssSelector("a[href*='create_account']");
    private final By errors = By.cssSelector(".alert-danger");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public LoginPage open() {
        driver.get(Config.baseUrl() + "connexion");
        wait.until(ExpectedConditions.presenceOfElementLocated(form));
        return this;
    }

    public boolean isFormDisplayed() {
        return visibleOrNull(email) != null && visibleOrNull(password) != null && visibleOrNull(submit) != null;
    }

    public boolean hasForgotPasswordLink() {
        return isPresent(forgotLink);
    }

    public boolean hasCreateAccountLink() {
        return isPresent(createAccountLink);
    }

    public void login(String mail, String pwd) {
        WebElement e = visible(email);
        e.clear();
        e.sendKeys(mail);
        WebElement p = visible(password);
        p.clear();
        p.sendKeys(pwd);
        click(visible(submit));
    }

    /** Attend un bandeau d'erreur AFFICHÉ et non vide ; retourne son texte ou "" si aucun. */
    public String waitForErrorMessage() {
        try {
            return wait.until(d -> {
                List<WebElement> list = d.findElements(errors);
                for (WebElement a : list) {
                    if (a.isDisplayed() && !a.getText().trim().isEmpty()) {
                        return a.getText().trim();
                    }
                }
                return null;
            });
        } catch (org.openqa.selenium.TimeoutException ex) {
            return "";
        }
    }

    public boolean isStillOnLoginPage() {
        return driver.getCurrentUrl().contains("connexion") && isPresent(form);
    }
}
